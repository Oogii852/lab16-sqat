package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ===== PR #1: спецификациас (test-design.md) гаргасан EP/BVA тестүүд =====

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @DisplayName("T2-T9: basePrice ангиудын зааг утгууд")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) exception")
    @DisplayName("T1, T10: хүчингүй насны зааг")
    @ValueSource(ints = {-1, 121})
    void basePriceRejectsOutOfRange(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @Test
    @DisplayName("T11: groupSize 1 (хамгийн бага хүчинтэй), энгийн өдөр 10000")
    void singlePersonWeekday() {
        assertEquals(10000, tp.finalPrice(30, false, 1));
    }

    @ParameterizedTest(name = "finalPrice(30, false, {0}) = {1}")
    @DisplayName("T13-T14: бүлгийн хөнгөлөлтийн зааг 9/10")
    @CsvSource({
        "9, 10000",
        "10, 8500"
    })
    void groupDiscountBoundary(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, true, 1) = {1}")
    @DisplayName("T15-T18: амралтын өдрийн нэмэгдэл яг 20%")
    @CsvSource({
        "30, 12000",
        "12, 6000",
        "70, 4800",
        "3, 0"
    })
    void weekendSurchargeIsTwentyPercent(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1));
    }

    @ParameterizedTest(name = "finalPrice({0}, true, 10) = {1}")
    @DisplayName("T19-T20: эхлээд 20% нэмэгдэл, дараа нь 15% хөнгөлөлт")
    @CsvSource({
        "30, 10200",
        "70, 4080"
    })
    void weekendThenGroupDiscount(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 10));
    }

    @Test
    @DisplayName("T21: finalPrice хүчингүй насанд exception дамжуулна")
    void finalPriceRejectsInvalidAge() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, false, 1));
    }

    // ===== PR #2: PIT-ийн дараа нэмсэн тестүүд (mutation score сайжруулах) =====

    @ParameterizedTest(name = "finalPrice({0}, false, {1}) = {2}")
    @DisplayName("Бүлгийн хөнгөлөлт бүх насны ангид, 10-аас их бүлэгт")
    @CsvSource({
        "30, 25, 8500",
        "12, 10, 4250",
        "70, 10, 3400",
        "3, 10, 0"
    })
    void groupDiscountAcrossAgeClasses(int age, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, false, groupSize));
    }

    @Test
    @DisplayName("Хүүхэд, амралтын өдөр, том бүлэг: 6000 * 85 / 100 = 5100")
    void childWeekendGroup() {
        assertEquals(5100, tp.finalPrice(12, true, 10));
    }

    @ParameterizedTest(name = "finalPrice(30, false, {0}) exception")
    @DisplayName("groupSize < 1 бүх утганд exception")
    @ValueSource(ints = {-5, -1, 0})
    void finalPriceRejectsNonPositiveGroup(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("finalPrice сөрөг насанд exception дамжуулна")
    void finalPriceRejectsNegativeAge() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(-1, true, 1));
    }
}
