package uk.co.tranning.worldplay;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.text.StringEscapeUtils;

public class WorldPlaySolver {

	private static final String COMMA_DELIMITER = ",";
	private List<Country> countries;
	private List<City> cities;
	private List<Estimate> tries;
	private List<City> possibleAnswers;
	private Stack<List<City>> previousAnswers;

	public WorldPlaySolver(List<String> arrayList) throws IOException {
		countries = new ArrayList<Country>();
		for (String line : Files.readAllLines(Paths.get(arrayList.getFirst()), StandardCharsets.UTF_8)) {
			countries.add(parseCountry(line));
		}
		cities = new ArrayList<City>();
		for (String line : Files.readAllLines(Paths.get(arrayList.getLast()), StandardCharsets.UTF_8)) {
			cities.add(parseCity(line));
		}
		reset();
	}

	public City parseCity(String line) {
		boolean inQuotes = false;
		boolean inArray = false;
		StringBuilder currentValue = new StringBuilder();
		int fieldNumber = 0;
		int stringLength = 0;
		int id = 0;
		String name = null;
		int nameLength = 0;
		int countryId = 0;
		int p = 0;
		float latitude = 0.0f;
		float longitude = 0.0f;
		String stateName = null;
		int containsUnicode = 0;
		List<String> alternativeNames = new ArrayList<>();
		for (char c : line.toCharArray()) {
			if (c == '"') {
				inQuotes = !inQuotes;
			} else if (c == '[') {
				inArray = true;
			} else if (c == ']') {
				alternativeNames.add(currentValue.toString());
				inArray = false;
			} else if (c == ',' && (!inQuotes || inArray)) {
				switch (fieldNumber) {
				case 0:
					id = Integer.parseInt(currentValue.toString());
					break;
				case 1:
					name = currentValue.toString();
					nameLength = stringLength - (containsUnicode * 5);
					break;
				case 2:
					countryId = Integer.parseInt(currentValue.toString());
					break;
				case 3:
					p = Integer.parseInt(currentValue.toString());
					break;
				case 4:
					latitude = Float.parseFloat(currentValue.toString());
					break;
				case 5:
					longitude = Float.parseFloat(currentValue.toString());
					break;
				case 6:
					stateName = currentValue.toString();
					break;
				case 7:
					alternativeNames.add(currentValue.toString());
					break;
				}
				fieldNumber++;
				stringLength = 0;
				currentValue = new StringBuilder();
				containsUnicode = 0;
			} else {
				if (c == '\\') {
					containsUnicode++;
				}
				if (c != ' ' && c != '-' && c != '.' && c != '\'') {
					stringLength++;
				}
				currentValue.append(c);
			}
		}
		return new City(id, name, nameLength, countryId, p, latitude, longitude, stateName,
				alternativeNames.toArray(new String[0]));
	}

	public Country parseCountry(String line) {
		String[] fields = line.split(COMMA_DELIMITER);
		return new Country(Integer.parseInt(fields[0]), fields[1], fields[2]);
	}

	public List<Estimate> getTries() {
		return new ArrayList<>(tries);
	}

	public void reset() {
		tries = new ArrayList<Estimate>();
		possibleAnswers = new ArrayList<City>(cities);
		previousAnswers = new Stack<List<City>>();
	}

	public void removeLastTry() {
		tries.removeLast();
		possibleAnswers = previousAnswers.pop();
	}

	public void inputGuessResult(String guess, String hints) {
		StringBuilder pattern = new StringBuilder();
		City guessedCity = findCity(guess);
		tries.add(new Estimate(guessedCity, hints));
		previousAnswers.push(possibleAnswers);
		boolean startsWith = false;
		boolean endsWith = false;
		boolean directionClue = false;
		for (char c : hints.toCharArray()) {
			if (startsWith) {
				possibleAnswers = possibleAnswers.stream().filter(i -> i.name().startsWith(Character.toString(c)))
						.toList();
				startsWith = false;
			} else if (endsWith) {
				possibleAnswers = possibleAnswers.stream().filter(j -> j.name().endsWith(Character.toString(c)))
						.toList();
				endsWith = false;
			} else if (directionClue) {
				if (c == 'N') {
					possibleAnswers = possibleAnswers.stream().filter(e -> e.latitude() > guessedCity.latitude())
						.toList();
				} else if (c == 'S') {
					possibleAnswers = possibleAnswers.stream().filter(f -> f.latitude() < guessedCity.latitude())
						.toList();
				} else if (c == 'E') {
					possibleAnswers = possibleAnswers.stream().filter(g -> g.longitude() > guessedCity.longitude())
						.toList();
				} else if (c == 'W') {
					possibleAnswers = possibleAnswers.stream().filter(h -> h.longitude() < guessedCity.longitude())
						.toList();
				}
				directionClue = false;
			} else if (c == '>') {
				possibleAnswers = possibleAnswers.stream().filter(a -> a.nameLength() > guessedCity.nameLength())
						.toList();
			} else if (c == '<') {
				possibleAnswers = possibleAnswers.stream().filter(b -> b.nameLength() < guessedCity.nameLength())
						.toList();
			} else if (c == '=') {
				possibleAnswers = possibleAnswers.stream().filter(d -> d.nameLength() == guessedCity.nameLength())
						.toList();
			} else if (c == '^') {
				startsWith = true;
			} else if (c == '$') {
				endsWith = true;
			} else if (c == '*') {
				directionClue = true;
			} else {
				pattern.append(c);
			}
		}
		if (!pattern.isEmpty()) {
			possibleAnswers = possibleAnswers.stream().filter(matchPattern(pattern.toString(), guessedCity))
					.toList();
		}
	}

	public Predicate<? super City> matchPattern(String pattern, City guessedCity) {
		return (a -> {
			if (a.nameLength() != guessedCity.nameLength() || removeUnicode(a.name()).length() != pattern.length()) {
				return false;
			} else {
				int position = 0;
				int cityPosition = 0;
				char[] guessedCityName = removeUnicode(guessedCity.name()).toCharArray();
				for (char d : pattern.toCharArray()) {
					if (cityPosition < guessedCityName.length) {
						char c = guessedCityName[cityPosition++];
						while (c == '.' || c == '-' || c == '\'' || c == ' ') {
							c = guessedCityName[cityPosition++];
						}
						char b = a.name().charAt(position++);
						if (b == ' ') {
							if (d != ' ') {
								return false;
							}
						} else if (b != '.' && b != '-' && b != '\'') {
							if (d == '_') {
								if (c == b) {
									return false;
								}
							} else if (d == ' ') {
								if (b != ' ') {
									return false;
								}
							} else {
								if (b != d) {
									return false;
								}
							}
						} else if (d == ' ') {
							return false;
						}
					} else {
						char b = a.name().charAt(position++);
						if (b == ' ') {
							if (d != ' ') {
								return false;
							}
						} else if (b != '.' && b != '-' && b != '\'') {
							if (d == ' ') {
								if (b != ' ') {
									return false;
								}
							}
						}
					}
				}
			}
			return true;
		});
	}

	private String removeUnicode(String name) {
		//return name.replace("\\u[0-9a-fA-F][4]", ":");
		return StringEscapeUtils.unescapeJava(name);
	}

	public City findCity(String guess) {
	      if (guess.contains(",")) {
	          String[] values = guess.split(",", -1);
	          if (values.length > 1) {
	        	  List<City> possibleCities = cities.stream().filter(c -> c.name().equalsIgnoreCase(values[0])).toList();
	        	  if (possibleCities.size() > 1) {
	        		  String countryCode = values[1];
	        		  int countryId = findCountryByCode(countryCode);
	        		  List<City> reducedByCountry = possibleCities.stream().filter(d -> d.countryId() == countryId).toList();
	        		  if (reducedByCountry.size() == 1) {
	        			  return reducedByCountry.getFirst();
	        		  } else {
	        			  String stateName = values[2];
	        			  return reducedByCountry.stream().filter(e -> e.stateName().equalsIgnoreCase(stateName)).toList().getFirst();
	        		  }
	        	  } else {
	        		  return possibleCities.getFirst();
	        	  }
	          }
	      }
    	  return cities.stream().filter(c -> c.name().equalsIgnoreCase(guess)).toList().getFirst();
	}

	private int findCountryByCode(String countryCode) {
		return countries.stream().filter(a -> a.code().equalsIgnoreCase(countryCode)).toList().getFirst().id();
	}

	public List<PatternConflict> getPatternParameterConflicts() {
		return new ArrayList<>();
	}

	public List<City> getPossibleAnswers() {
		return new ArrayList<>(possibleAnswers);
	}

}
