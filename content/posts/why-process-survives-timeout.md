---
title: 시간 제한이 지났는데 왜 프로그램이 남아 있을까
description: waitFor에 시간을 정해도 실행한 프로그램은 끝나지 않습니다. 기다리기를 그만두는 것과 끝내는 것은 다릅니다.
date: 2027-01-01
category: Java
tags: [Java, 프로세스, 타임아웃]
coverText: waitFor ≠ kill
---

## 겪은 일

서버가 문서를 PDF로 바꿀 때 다른 프로그램을 실행했습니다. 너무 오래 걸리면 포기하도록 시간 제한도 두었습니다. 그런데 **시간이 지난 뒤에도 그 프로그램이 죽지 않고 남아 있었습니다.**

원인은 단순했습니다. 시간이 지나면 기록만 남기고, 프로그램을 끝내는 코드가 없었습니다.

강제로 끝내는 한 줄을 더해 고쳤습니다.

```java
if (!process.waitFor(10, TimeUnit.SECONDS)) {
    process.destroyForcibly();
}
```

## 먼저 결론

**`waitFor`의 시간 제한은 "내가 얼마나 기다릴까"입니다.** 프로그램을 끝내는 시간이 아닙니다. 끝내려면 따로 끝내야 합니다.

## 왜 남아 있을까

식당에서 10분을 기다리다 나온다고 주방이 요리를 멈추지는 않습니다. 주문을 취소해야 멈춥니다.

`waitFor(10, TimeUnit.SECONDS)`도 같습니다. 10초가 지나면 `false`를 돌려줄 뿐입니다. 실행한 프로그램은 서버와 따로 움직이므로 계속 돕니다.

이런 일이 쌓이면 남은 프로그램이 메모리와 CPU를 차지하고, 열어 둔 파일을 놓지 않을 수 있습니다.

## 직접 확인하기

이 글을 위해 새로 만든 예제입니다. 60초 동안 쉬는 프로그램을 실행하고 4초만 기다립니다.

```text
1. 기다리기만 하기
   시간 안에 끝남: false
   아직 살아 있음: true
   종료 값 읽기: IllegalThreadStateException
2. 강제로 끝내고, 끝날 때까지 기다리기
   끝남: true
   아직 살아 있음: false
```

1번에는 함정이 하나 더 있습니다. 아직 끝나지 않은 프로그램의 종료 값을 `exitValue()`로 읽으면 **예외가 납니다.**

강제로 끝낸 바로 다음 줄에서도 조심해야 합니다. `destroyForcibly()`는 끝내라고 요청하고 바로 돌아오므로, 아주 잠깐은 살아 있을 수 있습니다. 그래서 끝날 때까지 한 번 더 기다립니다.

```java
if (!process.waitFor(10, TimeUnit.SECONDS)) {
    process.destroyForcibly();
    process.waitFor(5, TimeUnit.SECONDS);
    throw new IOException("변환 시간이 지났습니다");
}
int exitCode = process.exitValue();
```

시간이 지난 경우는 여기서 끝내고, 종료 값은 제대로 끝났을 때만 읽습니다.

## 애초에 왜 오래 걸릴까

정말 일이 많아서일 수도 있지만, **출력을 읽지 않아서** 멈춰 있을 수도 있습니다.

실행한 프로그램이 화면에 쓰는 글은 작은 통에 담겨 서버로 옵니다. 서버가 읽지 않으면 통이 가득 차고, 프로그램은 자리가 날 때까지 멈춥니다. 서버는 프로그램이 끝나기를 기다리니 서로 기다리게 됩니다.

같은 예제에서 글을 2만 줄 쓰는 프로그램을 실행했습니다.

```text
3. 많이 출력하는 프로그램의 출력을 읽지 않기
   시간 안에 끝남: false
4. 출력을 버리기
   시간 안에 끝남: true
```

출력이 필요 없으면 버리고, 필요하면 파일로 보냅니다.

```java
new ProcessBuilder(command)
    .redirectErrorStream(true)
    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
    .start();
```

제가 겪은 일의 원인이 이것이었는지는 기록에 없어 알 수 없습니다. 비슷한 일을 만나면 함께 확인할 곳입니다.

## 정리

다른 프로그램을 실행하는 코드에서는 이렇게 확인합니다.

1. 시간이 지나면 **끝내는 코드**가 있는가
2. 끝난 것을 **확인한 뒤** 종료 값을 읽는가
3. 출력을 **읽거나 버리는가**
4. 그 프로그램이 또 다른 프로그램을 띄우지는 않는가

4번은 `destroyForcibly()`가 실행한 프로그램 하나만 끝내기 때문입니다. 끝내기 **전에** `process.descendants()`로 그 아래에 뜬 것의 목록을 받아 두고 함께 끝냅니다. 먼저 끝내면 연결이 끊겨 찾지 못할 수 있습니다.

시간 제한 시험은 "오래 걸리면 실패로 처리되는가"에서 멈추지 말고, **남은 프로그램이 없는지**까지 봅니다.

## 참고

- [돌려 본 예제](https://github.com/dlrfdnwkd/dlrfdnwkd.github.io/blob/main/examples/process-timeout/ProcessTimeout.java)
- [Java 17: Process](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Process.html)
- [Java 17: ProcessBuilder](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ProcessBuilder.html)
