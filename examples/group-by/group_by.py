"""묶는 기준에 담당자를 넣으면 한 줄이 둘로 나뉘는 것을 보여 준다.

실행: python -X utf8 examples/group-by/group_by.py
"""
import sqlite3

db = sqlite3.connect(":memory:")
db.executescript("""
create table users (id integer primary key, name text, mail text);
insert into users values (1, '가람', 'garam@example.com'), (2, '나래', 'narae@example.com');

create table parts (id integer primary key, code text, name text, revision text);
insert into parts values (1, 'D-100', '책상', 'A'), (2, 'T-200', '상판', 'A'), (3, 'L-300', '다리', 'B');

create table part_links (parent_id integer, child_id integer, owner_id integer);
insert into part_links values (1, 2, 1), (1, 3, 1), (1, 3, 1), (1, 3, 2), (1, 3, 2);
""")

QUERIES = {
    "1. 담당자까지 묶는 기준에 넣기": """
        select p.code, c.code, c.name, c.revision, u.name, u.mail, count(c.id) as qty
        from part_links l
          join parts p on p.id = l.parent_id
          join parts c on c.id = l.child_id
          join users u on u.id = l.owner_id
        group by p.id, p.code, c.id, c.code, c.name, c.revision, u.name, u.mail
        order by c.code, u.name""",
    "2. 담당자는 하나만 고르기": """
        select p.code, c.code, c.name, c.revision, min(u.name), min(u.mail), count(c.id) as qty
        from part_links l
          join parts p on p.id = l.parent_id
          join parts c on c.id = l.child_id
          join users u on u.id = l.owner_id
        group by p.id, p.code, c.id, c.code, c.name, c.revision
        order by c.code""",
}

for title, sql in QUERIES.items():
    print(title)
    for row in db.execute(sql):
        print("  ", *row)
