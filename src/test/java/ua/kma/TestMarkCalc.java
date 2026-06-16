package ua.kma;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

@DisplayName("Tests for MarkCalculator")
public class TestMarkCalc {

    private final MarkCalculator markCalc = new MarkCalculator();

    @DisplayName("67 points should return D")
    @Test
    @Tag("simple")
    void mark67ReturnD() {
        String res = markCalc.calculateMark(67);
        assertEquals("D", res);
    }

    @DisplayName("Checking that marks from 61 to 100 are passed")
    @ParameterizedTest(name = "Mark {0} should be passed")
    @ValueSource(ints = {61, 67, 69, 99, 100})
    @Tag("simple")
    void testMarkFrom61To100Passed(int mark) {
        boolean res = markCalc.checkPassed(mark);
        assertTrue(res);
    }

    @DisplayName("Checking expected letter marks")
    @ParameterizedTest(name = "Mark {0} should return {1}")
    @CsvSource({"67, D", "76, C", "88, B", "95, A" })
    @Tag("simple")
    void testMarkReturnsExpectedLetter(int mark, String expectedMark) {
        assertEquals(expectedMark, markCalc.calculateMark(mark));
    }

    @DisplayName("Dynamic tests for different marks")
    @TestFactory
    @Tag("interesting")
    Stream<DynamicTest> dynamicMarkTests() {
        List<MarkCase> testCases = List.of(
                new MarkCase(96, "A"),
                new MarkCase(87, "B"),
                new MarkCase(72, "C"),
                new MarkCase(67, "D"),
                new MarkCase(22, "F")
        );

        return testCases.stream().map(testCase -> dynamicTest(
                        testCase.mark + " should be " + testCase.expectedMark,
                        () -> assertEquals(testCase.expectedMark, markCalc.calculateMark(testCase.mark))));
    }

    private record MarkCase(int mark, String expectedMark) {
    }

    @DisplayName("Passed student should not receive F")
    @ParameterizedTest(name = "Checking mark {0}")
    @ValueSource(ints = {95, 67, 61, 60, 45, 22})
    @Tag("interesting")
    void passedStudentShouldNotReceiveF(int mark) {
        assumeTrue(markCalc.checkPassed(mark), "This test is only for students who passed");
        String result = markCalc.calculateMark(mark);
        assertNotEquals("F", result);
    }
}
