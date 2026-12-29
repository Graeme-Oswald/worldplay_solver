/**
 * 
 */
package uk.co.tranning.worldplay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for solving worldplay
 */
class WorldPlaySolverTest {

	private WorldPlaySolver solver;
	
	@BeforeEach
	void setUp() throws IOException {
		List<String> args = new ArrayList<>();
		args.add("countries.csv");
		args.add("cities.csv");
		solver = new WorldPlaySolver(args);
	}

	@Test
	void testParseCountry() {
		Country country = solver.parseCountry("1,AD,Andorra");
		assertNotNull(country);
		assertEquals(1, country.id());
		assertEquals("AD", country.code());
		assertEquals("Andorra", country.name());
	};

	@Test
	void testParseCountryWithAmpersand() {
		Country country = solver.parseCountry("4,AG,Antigua & Barbuda");
		assertNotNull(country);
		assertEquals(4, country.id());
		assertEquals("AG", country.code());
		assertEquals("Antigua & Barbuda", country.name());
	};
	
	@Test
	void testParseCountryWithDiacriticalMark() {
		Country country = solver.parseCountry("35,CI,C\u00f4te d\u2019Ivoire");
		assertNotNull(country);
		assertEquals(35, country.id());
		assertEquals("CI", country.code());
		assertEquals("C\u00f4te d\u2019Ivoire", country.name());
	};

	@Test
	void testParseCity() {
		City city = solver.parseCity("1,Andorra la Vella,1,22886,42.5063,1.5218,,[\"Andorra\"]");
		assertNotNull(city);
		assertEquals(1, city.id());
		assertEquals("Andorra la Vella", city.name());
		assertEquals(1, city.countryId());
		assertEquals(22886, city.p());
		assertEquals(42.5063f, city.latitude());
		assertEquals(1.5218f, city.longitude());
		assertEquals(14, city.nameLength());
		assertEquals("", city.stateName());
		assertNotNull(city.alternativeNames());
		assertEquals(1, city.alternativeNames().length);
		assertEquals("Andorra", city.alternativeNames()[0]);
	};


	@Test
	void testParseUSACity() {
		City city = solver.parseCity("1287,St. Louis,196,279695,38.627,-90.198,\"Missouri\",[\"saint louis\"]");
		assertNotNull(city);
		assertEquals(1287, city.id());
		assertEquals("St. Louis", city.name());
		assertEquals(196, city.countryId());
		assertEquals(279695, city.p());
		assertEquals(38.627f, city.latitude());
		assertEquals(-90.198f, city.longitude());
		assertEquals(7, city.nameLength());
		assertEquals("Missouri", city.stateName());
		assertNotNull(city.alternativeNames());
		assertEquals(1, city.alternativeNames().length);
		assertEquals("saint louis", city.alternativeNames()[0]);
	};

	@Test
	void testFindCity() {
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1594, answers.size());
		City city = solver.findCity("london");
		assertNotNull(city);
		assertEquals("London", city.name());
		assertEquals(6, city.nameLength());
	}
	
	@Test
	void solveFirstPuzzle() {
		solver.inputGuessResult("Sydney", "<");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(300, answers.size());
		solver.inputGuessResult("Rome", "=____");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(62, answers.size());
		solver.inputGuessResult("Lima", "*N____");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(38, answers.size());
		//answers.stream().forEach(a->System.out.println(a.name()));
		solver.inputGuessResult("Oslo", "Oslo");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Oslo", answers.getFirst().name());
	}
	
	@Test
	void solveSecondPuzzle() {
		solver.inputGuessResult("Shanghai", ">");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(506, answers.size());
		solver.inputGuessResult("Stockholm", "=___c__o__");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Barcelona", answers.getFirst().name());
	}
	
	@Test
	void solveThirdPuzzle() {
		solver.inputGuessResult("Mesa", ">");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1485, answers.size());
		solver.inputGuessResult("Mexico City", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1146, answers.size());
		solver.inputGuessResult("New York", ">");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(390, answers.size());
		solver.inputGuessResult("San Diego", "=_a__ ____");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		answers.stream().forEach(a->System.out.println(a.name()));
		assertEquals(2, answers.size());
		assertEquals("Cape Town", answers.getFirst().name());
	}
	
	@Test
	void solveFourthPuzzle() {
		solver.inputGuessResult("Nairobi", ">");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(729, answers.size());
		solver.inputGuessResult("Casablanca", ">");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(196, answers.size());
		solver.inputGuessResult("Washington", "*E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(149, answers.size());
		solver.inputGuessResult("Birmingham", "*S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(132, answers.size());
		solver.inputGuessResult("Las Palmas de Gran Canaria", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(129, answers.size());
		solver.inputGuessResult("Reggio Calabria", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(109, answers.size());
		solver.inputGuessResult("Rio de Janeiro", "Rio de Janeiro");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		answers.stream().forEach(a->System.out.println(a.name()));
		assertEquals(1, answers.size());
		assertEquals("Rio de Janeiro", answers.getFirst().name());
	}
	
	@Test
	void solveFifthPuzzle() {
		solver.inputGuessResult("Mogadishu", "<");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1088, answers.size());
		solver.inputGuessResult("Cape Town", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(865, answers.size());
		solver.inputGuessResult("Luanda", "=_____a");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(48, answers.size());
		solver.inputGuessResult("Ankara", "___a_a");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(12, answers.size());
		solver.inputGuessResult("Havana", "___a_a");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(3, answers.size());
		solver.inputGuessResult("Manama", "___a_a");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(2, answers.size());
		solver.inputGuessResult("M\\u00e1laga", "___a_a");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(2, answers.size());
		solver.inputGuessResult("Ottawa", "Ottawa");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Ottawa", answers.getFirst().name());
	}
	
	@Test
	void solveDirectionPuzzle() {
		solver.inputGuessResult("Accra", ">");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1294, answers.size());
		solver.inputGuessResult("Nairobi", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(283, answers.size());
		solver.inputGuessResult("Madrid", "=______");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(153, answers.size());
		solver.inputGuessResult("London,GB", "*E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(102, answers.size());
		solver.inputGuessResult("Berlin", "*S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(94, answers.size());
		solver.inputGuessResult("Zagreb", "*E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(67, answers.size());
		solver.inputGuessResult("Ankara", "A_____");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(6, answers.size());
		solver.inputGuessResult("Astana", "A___n_");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Mumbai", "*N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Riyadh", "*N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Aarhus", "A____s");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Athens", answers.getFirst().name());
	}
	
	@Test
	void solveStartsWithPuzzle() {
		solver.inputGuessResult("Hyderabad", "<");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1088, answers.size());
		solver.inputGuessResult("Delhi", ">");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(788, answers.size());
		solver.inputGuessResult("Baghdad", "<^B");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(26, answers.size());
		solver.inputGuessResult("Beirut", "=");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(26, answers.size());
		solver.inputGuessResult("Bilbao", "*S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(17, answers.size());
		//+
		solver.inputGuessResult("Bogot\\u00e1", "Bogot_");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Bogot\\u00e1", answers.getFirst().name());
	}
	
	@Test
	void solveAnotherDirectionPuzzle() {
		solver.inputGuessResult("Christchurch", "<");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1469, answers.size());
		solver.inputGuessResult("Adelaide", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(865, answers.size());
		solver.inputGuessResult("Sydney", ">");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(282, answers.size());
		solver.inputGuessResult("Geelong", "_______");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(167, answers.size());
		solver.inputGuessResult("Bawshar", "_a_____");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(35, answers.size());
		solver.inputGuessResult("Gazipur", "*W");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(32, answers.size());
		solver.inputGuessResult("Hamburg", "*W");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(14, answers.size());
		solver.inputGuessResult("Jackson", "*E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(10, answers.size());
		solver.inputGuessResult("Nairobi", "*N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(7, answers.size());
		solver.inputGuessResult("Palermo", "*N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(3, answers.size());
		solver.inputGuessResult("Raleigh", "_a__i__");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Nanning", "_a__i__");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Lansing", "*E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Cardiff", answers.getFirst().name());
	}
	
	@Test
	void solveAnotherPuzzle() {
		solver.inputGuessResult("Hanoi", ">");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1294, answers.size());
		solver.inputGuessResult("Phnom Penh", "<");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(788, answers.size());
		solver.inputGuessResult("Beijing", ">");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(223, answers.size());
		solver.inputGuessResult("Shanghai", "^S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(28, answers.size());
		solver.inputGuessResult("Surabaya", "*S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(3, answers.size());
		solver.inputGuessResult("Santiago", "Sa______");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Salvador", answers.getFirst().name());
	}
	
	@Test
	void solveYetAnotherPuzzle() {
		solver.inputGuessResult("Nezahualc\\u00f3yotl", "<");
		List<City> answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1559, answers.size());
		solver.inputGuessResult("San Francisco", "=");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(53, answers.size());
		solver.inputGuessResult("Milton Keynes", "*S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(49, answers.size());
		solver.inputGuessResult("Sidi Bel Abbes", "_i_____ ____s");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		answers.stream().forEach(a->System.out.println(a.name()));
		assertEquals(1, answers.size());
		assertEquals("Niagara Falls", answers.getFirst().name());
	}
	
	@Test
	void verifyMatchPattern() {
		City firstCity = new City(2, "Bahir Dar", 0, 0, 0, 0, 0, "Bahir Dir", null);
		City guessedCity = new City(1, "San Diego", 0, 0, 0, 0, 0, "San Diego", null);
		Predicate<? super City> matchPatternPredicate = solver.matchPattern("_a__ ____", guessedCity);
		assertFalse(matchPatternPredicate.test(firstCity));
		City secondCity = new City(3, "N'Djamena", 0, 0, 0, 0, 0, "N'Djamena", null);
		assertFalse(matchPatternPredicate.test(secondCity));
		City thirdCity = new City(4, "Las Vegas", 0, 0, 0, 0, 0, "Las Vegas", null);
		assertFalse(matchPatternPredicate.test(thirdCity));
		City fourthCity = new City(4, "Cape Town", 0, 0, 0, 0, 0, "Cape Town", null);
		assertTrue(matchPatternPredicate.test(fourthCity));
		City fifthCity = new City(4, "Pago Pago", 0, 0, 0, 0, 0, "Pago Pago", null);
		assertTrue(matchPatternPredicate.test(fifthCity));
	}
	
}
