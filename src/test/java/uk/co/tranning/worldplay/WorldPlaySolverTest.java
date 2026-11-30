/**
 * 
 */
package uk.co.tranning.worldplay;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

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
		solver.inputGuessResult("Lima", "N____");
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
		assertEquals(1, answers.size());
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
		solver.inputGuessResult("Washington", "E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(149, answers.size());
		solver.inputGuessResult("Birmingham", "S");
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
		solver.inputGuessResult("London,GB", "E");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(102, answers.size());
		solver.inputGuessResult("Berlin", "S");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(94, answers.size());
		solver.inputGuessResult("Zagreb", "E");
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
		solver.inputGuessResult("Mumbai", "N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Riyadh", "N");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		solver.inputGuessResult("Aarhus", "A____s");
		answers = solver.getPossibleAnswers();
		assertNotNull(answers);
		assertEquals(1, answers.size());
		assertEquals("Athens", answers.getFirst().name());
	}
	
}
