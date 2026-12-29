package uk.co.tranning.worldplay;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Main {

	public static void main(String[] args) throws IOException {
		String[] wordListFilePaths = {"countries.csv", "cities.csv"};
		WorldPlaySolver solver = new WorldPlaySolver(new ArrayList<>(Arrays.asList(wordListFilePaths)));
	    System.out.println("The Worldplay Solver CLI");
	    System.out.println("Commands:");
	    System.out.println(
	        " !done\t\tyou're done guessing a hidden city.  this will reset the state of the solver for you to guess a new hidden city");
	    System.out.println(" !tries\t\tsee the tries entered");
	    System.out.println(" !remove_last\tremove the last try entered");
	    System.out.println(" !exit\t\texit\n");

	    BufferedReader in =
	    		new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

	    while (true) {
	      System.out.println("Please enter your last city and hint");
	      String userInput = in.readLine();
	      if (userInput == null) {
	        System.err.println("EOFError: EOF when reading a line");
	        System.exit(1);
	      }
	      boolean reset = false;

	      if (userInput.contains(":")) {
	          String[] values = userInput.split(":", -1);
	          if (values.length < 2) {
	            System.out.println("Invalid format");
	            continue;
	          }
	            solver.inputGuessResult(values[0], values[1]);
	            List<PatternConflict> conflicts = solver.getPatternParameterConflicts();
	            if (!conflicts.isEmpty()) {
	              for (PatternConflict conflict : conflicts) {
	                System.out.println(conflict.letter() + ": " + conflict.message());
	              }
	              solver.removeLastTry();
	              System.out.println("Your last try has been removed");
	              continue;
	          }
	            List<City> answers = solver.getPossibleAnswers();
	            System.out.println("Number of possible answers : " + answers.size());
	            answers.stream().limit(10).forEach(a -> System.out.println(a.name()));
	        } else if (userInput.equals("!done")) {
	        reset = true;
	      } else if (userInput.equals("!remove_last")) {
	        solver.removeLastTry();
	        System.out.println("Your last try has been removed");
	        continue;
	      } else if (userInput.equals("!tries")) {
	        if (solver.getTries().isEmpty()) {
	          System.out.println("No tries entered");
	        } else {
	          for (int i = 0; i < solver.getTries().size(); i++) {
	            System.out.println("\tTry " + i + ": " + solver.getTries().get(i));
	          }
	        }
	        continue;
	      } else if (userInput.equals("!exit")) {
	        System.exit(0);
	      } else {
	        System.out.println("Invalid input");
	      }

	      if (reset) {
	        solver.reset();
	        System.out.println("The state is reset");
	        continue;
	      }
	    }
	}
}

