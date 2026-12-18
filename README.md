# Лаб 16 — Эцсийн нэгтгэсэн даалгавар (lab16-sqat)

**Овог нэр:** Бямбажавын Отгонсүх  
**Оюутны код:** B242270021  
**Хичээл:** F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Орчны хувилбар (`results/versions.txt`):

```text
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-48-generic", arch: "amd64", family: "unix"
```

## Урсгал

1. **Тест дизайн** — [`test-design.md`](test-design.md): EP ангиуд, BVA зааг утгууд, тестийн төлөвлөгөө
   (тестүүдээс ӨМНӨ тусдаа commit-оор орсон, `git log`-оос харагдана).
2. **Репо + хамгаалагдсан main** — ruleset: PR заавал, «build» status check, force push хориглосон.
   Шууд push татгалзсан гаралт: [`results/direct-push-rejected.txt`](results/direct-push-rejected.txt).
3. **PR #1** (`feature/spec-tests`) — спецификациас тест → улаан CI → алдаа бүрд тусдаа засвар commit → ногоон.
4. **PR #2** (`feature/mutation`) — PIT mutation score хэмжиж, нэмэлт тестээр сайжруулсан.

## Эхлэлийн байдал

- `mvn -B clean verify`: 8 тест ногоон, мөрийн хамралт 100% ([`results/jacoco-start.csv`](results/jacoco-start.csv),
  [`results/mvn-verify-start.txt`](results/mvn-verify-start.txt)) — гэвч код спецификациас зөрдөг.

- PIT ([`results/pit-start.txt`](results/pit-start.txt)): `>> Generated 31 mutations Killed 23 (74%)` — 100% хамралттай байхад ч 8 мутант амьд үлдсэн.

## Олдсон алдаанууд (PR #1)

Спецификацийн тестүүдийг нэмэхэд 28 тестээс 7 нь улаан гарсан
([`results/mvn-test-red.txt`](results/mvn-test-red.txt)). Унасан тестийн тоо ≠ алдааны тоо: тэдгээр нь кодын 3 өөр
байрлалаас үүдэлтэй. Мөрийн дугаар нь starter-ын `src/main/java/mn/edu/must/sqat/TicketPricing.java`-ийнх.

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | 36: `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries` (age=6): «expected: <5000> but was: <0>» | Зааг (off-by-one, 5/6) |
| 2 | 42: `if (age > 65)` | 65-120 нас (ахмад) 4000 | `basePriceAtBoundaries` (age=65): «expected: <4000> but was: <10000>» | Зааг (`>` ба `>=` андуурсан, 64/65) |
| 3 | 55: `price = price + price / 20;` | weekend бол суурь үнэ дээр 20% нэмэгдэл | `weekendSurchargeIsTwentyPercent` (age=30): «expected: <12000> but was: <10500>»; `weekendThenGroupDiscount` (age=30): «expected: <10200> but was: <8925>» | Тогтмол (`/ 20` = 5%, 20% бол `/ 5`) |

Засвар бүр зөвхөн `src/main`-ийг өөрчилсөн тусдаа commit-оор хийгдсэн (`fix(#1)`, `fix(#2)`, `fix(#3)`).
Засварын дараа `mvn -B clean verify` бүрэн ногоон: [`results/mvn-verify-fixed.txt`](results/mvn-verify-fixed.txt).

## Mutation testing — PIT (PR #2)

| Үе | Файл | Generated | Killed | Score | Амьд үлдсэн (mutator) |
|---|---|---|---|---|---|
| Starter (8 тест, алдаатай код) | `results/pit-start.txt` | 31 | 23 | 74% | 8 |
| PR #2-оос өмнө | `results/pit-before.txt` | 31 | 31 | 100% | 0 |
| PR #2-ын дараа | `results/pit-after.txt` | 31 | 31 | 100% | 0 |

Нэмсэн тестүүд (`TicketPricingTest`, PR #2):

- `groupDiscountAcrossAgeClasses` — 15% хөнгөлөлтийг хүүхэд/ахмад/багачуудын ангид болон 10-аас их бүлэгт (25) шалгана;
  `groupSize >= 10` нөхцөлийн ба `price * 85 / 100` арифметикийн мутантуудыг зөвхөн том хүний үнээр биш, өөр суурь
  үнээр ч барина.
- `childWeekendGroup` — нэмэгдэл ба хөнгөлөлтийн дараалал хүүхдийн үнэ дээр (6000 * 85 / 100 = 5100).
- `finalPriceRejectsNonPositiveGroup` — `groupSize < 1` нөхцөлийн сөрөг утгууд (-5, -1, 0).
- `finalPriceRejectsNegativeAge` — `finalPrice` доод хүчингүй насанд exception дамжуулдаг эсэх.

PR #1-ийн зааг тестүүдийн дараа PIT бүх 31 мутантыг алсан (100%). Шалтгаан: test-design.md-ийн
BVA тест бүр зааг утгыг хоёр талаас нь, хүлээгдэх утгыг ЯГ (`assertEquals`) шалгадаг тул ConditionalsBoundary
(`<` ↔ `<=`), NegateConditionals, Math (`/ 5` ↔ `* 5`, `* 85 / 100`) мутантууд бүгд ядаж нэг тестийг унагаана.
Амьд мутант үлдээгүй тул PR #2-ын тестүүдийг score өсгөх биш, ирээдүйн регрессээс хамгаалах (бусад насны ангид
хөнгөлөлт, сөрөг groupSize) зорилгоор нэмсэн; дараа нь score 100% хэвээр (31/31).

## Review

PR #1-д `review-checklist.md`-ийн чиглэлүүдээр (Зөв байдал, Тестүүд, Процесс) self-review хийж inline сэтгэгдлүүд үлдээсэн.

## Дүгнэлт

BVA техник гурван алдааг бүгдийг барив: 5/6 ба 64/65-ын зааг тестүүд нь `<=`/`>` андуурсан хоёр off-by-one алдааг,
амралтын өдрийн үнийг ЯГ утгаар шалгасан тест нь 20%-ийн оронд 5% нэмдэг тогтмолын алдааг илрүүлсэн.
EP ангиуд нь аль утгыг тестлэхийг, BVA нь яг хаана алдаа нуугдаж болохыг зааж өгсөн тул тестүүдийг кодыг
харалгүйгээр, зөвхөн спецификациас бичих боломжтой байв.
Starter-ын 8 "ногоон" тест юу ч олоогүй шалтгаан нь бүгд ангийн ДУНДААС (3, 12, 30, 70 нас) утга авч, заагийг
огт шалгаагүй, амралтын өдрийн тест нь зөвхөн чиглэлийг (`>`) шалгаж хэмжээг шалгаагүйд байв.
Тиймээс starter дээр мөрийн хамралт 100% байсан ч PIT-ийн score 74% байсан нь хамралт зөвхөн мөр ажилласныг,
mutation score харин тест үр дүнг үнэхээр шалгаж байгааг хэмждэгийг харуулав.
Засвар хийсний дараа PIT-ийн score 100% (31/31), PR #2-ын дараа 100% (31/31) болсон.
Алдаа бүрийг тусдаа commit-оор засаж, PR-ын Checks-д улаан → ногоон түүх үлдээсэн нь хэн, юуг, яагаад өөрчилснийг
хожим хянахад хялбар болгоно.
Branch protection нь main руу шууд push хийхийг хориглож, бүх өөрчлөлтийг ногоон CI-тай PR-аар оруулахыг албадсан.
Бодит ажилд энэ урсгалыг шаардлага → EP/BVA хүснэгт → тест → засвар → PIT гэсэн дарааллаар PR бүрд хэрэглэж,
CI-ийн хамралтын хаалгыг mutation score-оор нөхөх нь "ногоон боловч сул" тестээс хамгаална.
