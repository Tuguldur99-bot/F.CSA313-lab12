# F.CSA313 Lab 12: Загварт суурилсан тест ба мини model checker

- **Нэр:** Ц.Төгөлдөр
- **Оюутны код:** B232270050
- **Хичээл:** F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

```
Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
Maven home: /mnt/d/Program Files/Apache/Maven/apache-maven-3.9.11
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.58.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## AI ашигласан тухай

Энэ лабораторийн ажлыг гүйцэтгэхэд Claude (AI туслах)-ийг алхам алхмаар заавар өгөх, Mermaid диаграм, тест болон checker-ийн кодын ноорог, README-ийн загвар бэлтгэхэд ашигласан. Бүх командыг өөрийн компьютер дээр өөрөө ажиллуулсан бөгөөд README-ийн тоо бүр `results/` хавтсын бодит гаралтаас авсан болно.

## A. FSM диаграм (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin = true (true)
    IDLE --> IDLE : ejectCoin / ignored (false)
    IDLE --> IDLE : turnCrank / ignored (false)
    IDLE --> IDLE : refill(n > 0) / gumballs += n (true)

    READY --> READY : insertCoin / extra coin returned (false)
    READY --> IDLE : ejectCoin / coin returned, hasCoin = false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense gumball (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense gumball (true)
    READY --> READY : refill(n > 0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / coin returned (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignored (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignored (false)
    SOLD_OUT --> IDLE : refill(n > 0) / gumballs += n (true)
```

Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) ба эхлэлийн 2 шилжилт. Үл тоомсорлогдох (өөр рүүгээ буцах) шилжилтүүдийг бүгдийг тэмдэглэсэн. Бүх төлөвт `refill(n <= 0)` нь юуг ч өөрчлөхгүй (false) бөгөөд энэ нь диаграмд оруулаагүй, доорх хүснэгтэд тусдаа мөр болгон тэмдэглэсэн.
