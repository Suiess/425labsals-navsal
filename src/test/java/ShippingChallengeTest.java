import net.jqwik.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class ShippingChallengeTest {
    OrderService service = new OrderService();


    @ParameterizedTest
    @CsvFileSource(resources = "/shipping_data.csv", numLinesToSkip = 1)
    void testShippingWithCsv(int zone, double weight, double expected) {
        assertEquals(expected, service.calculateShipping(zone, weight), 0.001);
    }


    static Stream<Arguments> provideShippingData() {
        return Stream.of(
                Arguments.of(1, 0.1, 5.1),
                Arguments.of(1, 50.0, 55.0),
                Arguments.of(2, 0.1, 10.2),
                Arguments.of(2, 50.0, 110.0),
                Arguments.of(3, 0.1, 20.5),
                Arguments.of(3, 50.0, 270.0)
        );
    }

    @ParameterizedTest
    @MethodSource("provideShippingData")
    void testShippingWithMethodSource(int zone, double weight, double expected) {
        assertEquals(expected, service.calculateShipping(zone, weight));
    }


    @Provide
    Arbitrary<ShippingBundle> validShippingBundles() {
        Arbitrary<Integer> zones = Arbitraries.integers().between(1, 3);
        Arbitrary<Double> weights = Arbitraries.doubles().between(0.1, 50.0);
        return Combinators.combine(zones, weights).as(ShippingBundle::new);
    }

    @Property
    void feeIsAlwaysHigherThanBase(@ForAll("validShippingBundles") ShippingBundle bundle) {
        double baseRate = switch (bundle.zone) {
            case 1 -> 5.0;
            case 2 -> 10.0;
            case 3 -> 20.0;
            default -> 0.0;
        };
        assertTrue(service.calculateShipping(bundle.zone, bundle.weight) > baseRate);
    }


    record ShippingBundle(int zone, double weight) {}
}