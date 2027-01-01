---
title: 복사해 두었는데 왜 파일이 0바이트일까
description: 쓰기용으로 파일을 여는 순간 내용이 비워집니다. 복사를 더해도 소용없었던 이유와 안전하게 고쳐 쓰는 순서를 정리합니다.
date: 2027-01-01
category: Java
tags: [Java, 파일, 스트림]
coverText: open → 0 byte
---

## 겪은 일

PDF에 결재 정보를 찍어 **같은 파일에 다시 저장하는 기능**이 있었습니다. 방금 만든 PDF를 그대로 읽어 쓰도록 바꿨더니 파일이 **0바이트**가 됐습니다.

같은 파일을 읽으면서 쓰는 것이 걱정되어, 읽기 전에 복사본을 만들게 했습니다. 그래도 0바이트였습니다.

원인은 **쓰기용으로 여는 순간 파일이 비워진다**는 것이었습니다. 복사도 이미 비워진 뒤에 하고 있었습니다. 비워지지 않은 다른 곳의 파일을 읽게 해서 고쳤습니다.

한 달 뒤 예약 작업에서도 같은 0바이트 오류를 고쳤습니다. 지금은 **읽을 파일을 먼저 따로 두고, 그다음에** 쓰기용으로 엽니다.

## 먼저 결론

- `new FileOutputStream(file)`은 **쓸 때가 아니라 열 때** 파일을 비웁니다.
- 같은 파일을 고쳐 쓸 때는 **새 파일에 다 쓴 뒤 바꿉니다.**

## 왜 비워질까

이 글을 위해 새로 만든 예제입니다. `contract`라고 적힌 파일을 읽어 뒤에 도장을 찍습니다.

```java
// 여는 순간 비워진다
try (OutputStream out = new FileOutputStream(file.toFile())) {
    stamp(file, out);  // 읽을 것이 없다
}
```

```text
1. 같은 파일을 쓰기용으로 열고 읽기
   읽은 내용: ""
   오류: 빈 파일입니다
   끝난 뒤 파일: ""
```

`FileOutputStream`은 따로 정하지 않으면 **처음부터 새로 쓰겠다**는 뜻으로 파일을 엽니다. 그래서 예전 내용을 바로 지웁니다. 아직 한 글자도 쓰지 않았어도 그렇습니다.

## 복사했는데 왜 그대로였을까

복사하는 코드를 함수 안에 넣었기 때문입니다.

```java
copyThenStamp(file, new FileOutputStream(file.toFile()));
```

Java는 함수를 부르기 전에 **괄호 안의 값을 먼저** 만듭니다. 순서를 풀어 쓰면 이렇습니다.

1. `new FileOutputStream(file)`이 파일을 비웁니다.
2. `copyThenStamp`가 시작됩니다.
3. 비워진 파일을 복사합니다.

예제에서는 파일을 잘 닫으려고 `try`에서 먼저 열었지만 순서는 같습니다.

```text
2. 함수 안에서 복사한 뒤 읽기
   읽은 내용: ""
   오류: 빈 파일입니다
   끝난 뒤 파일: ""
```

함수 안만 보면 "복사하고, 읽고, 쓴다"로 맞아 보입니다. 문제는 함수를 **부르는 줄**에 있었습니다.

## 고치기: 순서 바꾸기

복사를 밖으로 꺼내 먼저 합니다.

```java
Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
try (OutputStream out = new FileOutputStream(file.toFile())) {
    stamp(copy, out);
}
```

```text
3. 먼저 복사하고, 그다음에 쓰기용으로 열기
   읽은 내용: "contract"
   끝난 뒤 파일: "contract [도장]"
```

## 더 안전하게: 다 쓴 뒤 바꾸기

순서를 바꿔도 남는 걱정이 있습니다. 쓰는 도중에 실패하면 원래 파일은 이미 비워진 뒤입니다.

그래서 새 파일에 끝까지 쓰고, 성공했을 때만 원래 파일과 바꿉니다.

```java
try (OutputStream out = Files.newOutputStream(result)) {
    stamp(file, out);
}
Files.move(result, file, StandardCopyOption.REPLACE_EXISTING);
```

일부러 도중에 실패하게 해도 원래 파일이 그대로 남았습니다.

```text
5. 4번에서 쓰는 도중에 실패하기
   읽은 내용: "contract"
   오류: 쓰는 도중에 실패했습니다
   끝난 뒤 파일: "contract"
```

새 파일은 원래 파일과 **같은 폴더**에 만드는 것이 좋습니다. 다른 디스크로 옮기면 이름만 바꾸는 것이 아니라 내용을 복사하게 되어, 그 도중에 실패할 수 있습니다.

## 정리

파일을 읽어서 고쳐 쓰는 코드는 이렇게 확인합니다.

1. 읽을 파일과 쓸 파일이 **같은 파일**인가
2. 쓰기용으로 **여는 줄**이 읽는 줄보다 먼저인가
3. 도중에 실패하면 **원래 파일이 남는가**

0바이트 파일을 만나면 쓰는 코드보다 **여는 코드**를 먼저 찾아봅니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/zero-byte/ZeroByte.java)
- [Java 17: FileOutputStream](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/FileOutputStream.html)
- [Java 17: Files](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/file/Files.html)
