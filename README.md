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

## B. Шилжилтийн хүснэгт ба тестүүд

Шилжилт бүрд `GumballMachineTest.java`-д НЭГ тест бий. Тест бүр: бэлтгэл дуудалт, event, assert (очих төлөв, буцаах утга, үлдэгдэл бохь, `dispensed`). `+` тэмдэгтэй мөрүүд нь 13 шилжилтээс гадуурх нэмэлт тест.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| I1 | [*] | `new GumballMachine(n)` | `n > 0` | IDLE | `init_positiveGumballs_goesToIdle` |
| I2 | [*] | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `init_zeroGumballs_goesToSoldOut` |
| 1 | IDLE | `insertCoin` | - | READY | `idle_insertCoin_goesToReady` |
| 2 | IDLE | `ejectCoin` | - | IDLE | `idle_ejectCoin_ignoredStaysIdle` |
| 3 | IDLE | `turnCrank` | - | IDLE | `idle_turnCrank_ignoredStaysIdle` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idle_refill_addsGumballsStaysIdle` |
| 5 | READY | `insertCoin` | - | READY | `ready_insertCoin_ignoredStaysReady` |
| 6 | READY | `ejectCoin` | - | IDLE | `ready_ejectCoin_goesToIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `ready_turnCrank_manyGumballs_goesToIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `ready_turnCrank_lastGumball_goesToSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `ready_refill_addsGumballsStaysReady` |
| 10 | SOLD_OUT | `insertCoin` | - | SOLD_OUT | `soldOut_insertCoin_rejectedStaysSoldOut` |
| 11 | SOLD_OUT | `ejectCoin` | - | SOLD_OUT | `soldOut_ejectCoin_ignoredStaysSoldOut` |
| 12 | SOLD_OUT | `turnCrank` | - | SOLD_OUT | `soldOut_turnCrank_ignoredStaysSoldOut` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOut_refill_goesToIdle` |
| + | дурын | `refill(n)` | `n <= 0` | өөрчлөлтгүй | `anyState_refillNonPositive_ignoredNoChange` |
| + | [*] | `new GumballMachine(n)` | `n < 0` | IllegalArgumentException | `init_negativeGumballs_throws` |

`results/mvn-test-B.txt`: **Tests run: 17, Failures: 0, Errors: 0, Skipped: 0** (BUILD SUCCESS).

**Юуг батлав, юуг батлаж чадсангүй.** Бүх тест ногоон гарсан нь 13 шилжилт бүр тест хийсэн эхлэлийн нөхцөл дээр спецификацийн дагуу төлөв, буцаах утга, үлдэгдэл бохь, `dispensed`-ийг өөрчилж байгааг баталсан. Харин тест нь зөвхөн assert хийсэн талбаруудыг шалгадаг тул assert хийгээгүй `hasCoin` талбар болон инвариантуудыг (I1-I3) шилжилтүүдийн ДАРААЛЛЫН дараа биелдэг эсэхийг баталж чадахгүй. Шилжилтийн 100% хамрах нь бүх дарааллыг (path) хамрах гэсэн үг биш.

## C. Мини bounded model checker

`ExplorerTest.java` нь JUnit тест бөгөөд event {insertCoin, ejectCoin, turnCrank, refill(2)}, эхний бохь {0, 1, 3}, гүн 0..5 дээр БҮХ дарааллыг (гүнийг өсгөж, хамгийн богино зөрчлийг эхэлж олохоор) гүйцэтгэж I1, I2, I3-ыг шалгана.

`results/checker-bug.txt` (BUILD FAILURE):

| Гүн | Шалгасан | Зөрчилтэй |
|---|---|---|
| 0 | 3 | 0 |
| 1 | 12 | 0 |
| 2 | 48 | 1 |
| 3 | 192 | 7 |
| 4 | 768 | 35 |
| 5 | 3072 | 153 |

- Шалгасан дарааллын нийт тоо: **4095** (хоосон дараалал оруулсан; хоосон биш 4092).
- Зөрчилтэй дарааллын тоо: **196**.
- **Хамгийн богино сөрөг жишээ (2 алхам):** эхний бохь = 1, дараалал = `[insertCoin, turnCrank]`, зөрчигдсөн инвариант = **I3** (`initialGumballs=1, sequence=[insertCoin, turnCrank], violated=I3, state=SOLD_OUT, hasCoin=true, gumballs=0`).

**Хэсэг B яагаад үүнийг алдсан бэ?** Энэ нь `ready_turnCrank_lastGumball_goesToSoldOut` шилжилтийн (READY + turnCrank, gumballs == 1) яг тэр дараалал: эхний бохь 1, insertCoin, turnCrank. Тест төлөв (SOLD_OUT), буцаах утга, `gumballs == 0`, `dispensed == 1`-ийг шалгасан боловч `hasCoin`-ийг assert хийгээгүй тул `hasCoin == true` хэвээр үлдсэнийг (I3 зөрчигдсөн) олж чадаагүй. Тест нь шилжилтийн ЦЭГ бүрт сонгосон assert-ээ л шалгадаг бол checker нь инвариантыг дарааллын төгсгөл бүрт автоматаар шалгадаг.

## D. Алдааг засах

**Алдаа:** `GumballMachine.turnCrank()` сүүлчийн бохийг гаргах үед (`gumballs == 0`) төлөвийг SOLD_OUT болгодог ч `hasCoin = false` болгохыг «мартсан» (`gumballs > 0` салаа дээр л хийдэг). Иймд `hasCoin == true`, `state == SOLD_OUT` болж I3 зөрчигдөнө.

**D1: регресс тест.** Засахаас өмнө сөрөг жишээг `GumballMachineTest`-д тест болгон нэмсэн: `regression_insertCoinThenTurnCrankOnLastGumball_clearsCoin`. `results/mvn-test-regression-red.txt`: **Tests run: 18, Failures: 1, Errors: 0**, BUILD FAILURE (регресс тест улаан).

**D2: засвар** (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн, commit `29d330d`):

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..40b9a17 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -64,6 +64,7 @@ public class GumballMachine {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
         return true;
```

Засварын дараа:

| Гүн | Шалгасан | Зөрчилтэй |
|---|---|---|
| 0 | 3 | 0 |
| 1 | 12 | 0 |
| 2 | 48 | 0 |
| 3 | 192 | 0 |
| 4 | 768 | 0 |
| 5 | 3072 | 0 |

- `results/checker-clean.txt`: нийт **4095** дараалал шалгасан, зөрчилтэй **0** (гүн 5 хүртэл зөрчилгүй), BUILD SUCCESS.
- `results/mvn-test-final.txt`: **Tests run: 19, Failures: 0, Errors: 0, Skipped: 0** (регресс тест болон checker орно), BUILD SUCCESS.

**«Гүн 5-д зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн дээрх хязгаарт, өөрөөр хэлбэл ≤ 5 event-тэй дараалал, эхний бохь 0/1/3, зөвхөн `refill(2)` дээр зөрчил байхгүйг баталсан. Бохийн тоо хязгааргүй өсч болох тул (6+ алхам, өөр эхний бохь, `refill`-ийн өөр утга шаардах алдааг) энэ хайлт хамрахгүй, иймээс bounded checker нь алдаа олоход хүчтэй ч бүрэн баталгаа өгдөггүй.

## Дүгнэлт

Загвараас гаргасан шилжилтийн тестүүд (17 тест) FSM-ийн шилжилт бүр спецификацийн дагуу ажиллаж байгааг, мөн ямар шилжилт хамрагдсаныг тодорхой нэрээр нь баримтжуулж өгсөн. Харин эдгээр тест нь assert хийсэн утгуудыг л шалгадаг тул `hasCoin` дахь алдааг (I3) олж чадаагүй. Инвариант шалгалт нь тухайн шилжилт бүрийг тусад нь бус, БҮХ богино дарааллын төгсгөлд ямар ч төлөвт үнэн байх ёстой шинж чанарыг шалгаж, 196 зөрчилтэй дарааллыг олсон ба хамгийн богино нь 2 алхамтай байсан. Тиймээс хоёр арга бие биеийг орлохгүй: загвараас гарсан тест нь регресс болж үлдэж хүлээгдэж буй үр дүнг баримтлах бол checker нь бидний бодож олоогүй оролтын хослолыг автоматаар хамардаг. Гэхдээ манай checker зөвхөн гүн 5, эхний бохь 0/1/3, `refill(2)` гэсэн хязгаартай тул «зөрчилгүй» гэдэг нь «алдаагүй» гэсэн баталгаа биш. TLA+ (TLC model checker) шиг багаж энэ лабын Хэсэг C-г «том» болгодог: бидний гараар бичсэн ойролцоогоор 30 мөр хайлтыг (event, эхний утга, гүнийг гараар сонгосон) спецификаци хэлээр бичсэн загвар дээр системтэй хийж, нэг төлөвийг давтан шалгахгүйгээр том орон зайг хамарч, зөрчсөн инвариантын хамгийн богино ул мөрийг автоматаар гаргадаг. Төлөвийн орон зай төгсгөлөг үед TLA+ нь бүх орон зайг дуустал шалгаж бодит баталгаа өгч чадна. Мөн олон процесс, цаг хугацааны шинж чанар (liveness) бүхий том системд гараар бичсэн brute force тэсэхгүй байх тул ийм багаж хэрэгтэй.
