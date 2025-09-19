/* File: codeBreaker.java
 * Names: Lydia Zhou & Sophie Zhang
 * Date: 12/21/24
 * Purpose: ICS4U Culminating Project - Code Breaker
 * Teacher: Mr. Anandarajan
  */

//import classes
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.util.Collections; 
import java.io.PrintWriter;
import java.io.File;
import java.io.*;

public class CodebreakerGame {

    //Initialize constant variables
    private static final String VALID_CHARS = "GRBYWP";
    private static final int SIZE = 4;
    private static final int TRIES = 10;

    //Initialize global variables
    public static String difficultyLevel;
    public static String gameMode = "";
    public static String continueGame = "";
    public static InputStreamReader ip = new InputStreamReader(System.in);
    public static BufferedReader br = new BufferedReader(ip);
    public static Random random = new Random();
    public static int gameNumber = 0;

    /** This method generates a random code depending on the difficulty level that the user selected and shuffles it.
      * Level 1: four repeated colours; Level 2: four different colours; Level 3: ABBB, ABCC, or AABB
      * @param N/A
      * @return ArrayList<Character> for the generated code
    **/
    public static ArrayList<Character> createCode() {
        char randomChar;
        ArrayList<Character> code = new ArrayList<Character>();
        if(difficultyLevel.equals("1")){     //LEVEL 1: four repeated colors
            randomChar = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
            for(int i = 0; i<SIZE; i++){
                code.add(randomChar);
            }
        } else if (difficultyLevel.equals("2")) {        //LEVEL 2: four different colors
            for (int i = 0; i<SIZE; i++){
                do {
                    randomChar = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                } while (code.contains(randomChar));
                code.add(randomChar);
            }
        } else {        //LEVEL 3: two repeated colors or three repeated colors
            int pattern = random.nextInt(3); // Randomly choose a pattern: 0, 1, or 2

            if (pattern == 0) {
                // Pattern 1: One color repeated 3 times, the other one different
                char repeatedColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                char uniqueColor;
                do {
                    uniqueColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                } while (uniqueColor == repeatedColor);

                code.add(repeatedColor);
                code.add(repeatedColor);
                code.add(repeatedColor);
                code.add(uniqueColor);

            } else if (pattern == 1) {
                // Pattern 2: One color repeated 2 times, two other different colors
                char repeatedColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                char firstUniqueColor, secondUniqueColor;

                do {
                    firstUniqueColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                } while (firstUniqueColor == repeatedColor);

                do {
                    secondUniqueColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                } while (secondUniqueColor == repeatedColor || secondUniqueColor == firstUniqueColor);

                code.add(repeatedColor);
                code.add(repeatedColor);
                code.add(firstUniqueColor);
                code.add(secondUniqueColor);

            } else {
                // Pattern 3: Two colors repeated 2 times each
                char firstColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                char secondColor;
                do {
                    secondColor = VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length()));
                } while (secondColor == firstColor);
                code.add(firstColor);
                code.add(firstColor);
                code.add(secondColor);
                code.add(secondColor);
            }
        }
        // Shuffle the code to randomize positions in the arraylist
        java.util.Collections.shuffle(code);
        return code;
    }

    /** This method finds the number of black pegs when given the correct code and the user's guess
      * @param ArrayList<Character> for the code, ArrayList<Character> for the guess
      * @return ArrayList<Character> for the hint with a sufficient number of b's added
    **/
    public static ArrayList<Character> findFullyCorrect(ArrayList<Character> code, ArrayList<Character> guess) {
        ArrayList<Character> hint = new ArrayList<Character>();
        for (int i = 0; i < code.size(); i++) {
            if (guess.get(i).equals(code.get(i))) {
                hint.add('b'); // 'b' for fully correct
                code.set(i, null); // Mark code peg as used
                guess.set(i, null); // Mark guess peg as used
            }
        }
        hint.addAll(findColorCorrect(code, guess)); //call the method that finds the number of white pegs
        return hint;
    }

    /** This method finds the number of white pegs when given the correct code and the user's guess
      * @param ArrayList<Character> for the code, ArrayList<Character> for the guess
      * @return ArrayList<Character> for the hint with a sufficient number of w's added
    **/
    public static ArrayList<Character> findColorCorrect(ArrayList<Character> code, ArrayList<Character> guess) {
        ArrayList<Character> colorCorrect = new ArrayList<Character>();
        for (int i = 0; i < guess.size(); i++) {
            if (guess.get(i) != null && code.contains(guess.get(i))) {
                colorCorrect.add('w'); // 'w' for color correct
                code.set(code.indexOf(guess.get(i)), null); // Mark as used
            }
        }
        return colorCorrect;
    }

    /** This method validates the user's guess
      * @param String for the user's guess
      * @return boolean that returns true if the guess is valid, false if it is not
    **/
    public static boolean validGuess(String guess) {
        if (guess.length() != SIZE) {
            return false;
        }
        for (int i = 0; i < guess.length(); i++) {
            if (!VALID_CHARS.contains(String.valueOf(guess.charAt(i)))) {//if the guess contains a character that is not in the valid characters
                return false;
            }
        }
        return true;//passes all tests
    }

    /**This method saves the final gameboard to the file
      * @param PrintWriter to write to the file, guessHistory and clueHistory in ArrayList<String> format
      * @return void 
    **/
    public static void saveGame(PrintWriter output, ArrayList<String> guessHistory, ArrayList<String> clueHistory, String gameMode, String winner){
        //save game to file
        gameNumber++;
        output.println("--------- GAME "+gameNumber+" ---------");
        output.println("Gamemode: "+gameMode+" | Difficulty: "+difficultyLevel+" | Winner: "+winner);
        output.println("*********************************************");
        for (int i = 0; i < guessHistory.size(); i++) {
            if(i<9){//print an extra space for good form
                output.print("Guess  "+(i+1)+": ");
            }
            else{
                output.print("Guess "+(i+1)+": ");

            }
            output.println(guessHistory.get(i)+" | Clue: " + clueHistory.get(i));
        }
        output.println("\n\n");
    }

    /**This method prints a guess with colour using ANSI codes
     *  @param String guess to be printed
     *  @return Void
     */
    public static void printGuess(String guess){
        for(int i = 0; i<guess.length(); i++){
            if(guess.charAt(i)=='G'){
                System.out.print("\u001B[32m"+"G");
            }
            else if (guess.charAt(i)=='R'){
                System.out.print("\u001B[31m"+"R");
            }
            else if (guess.charAt(i)=='B'){
                System.out.print("\u001B[34m"+"B");
            }
            else if (guess.charAt(i)=='Y'){
                System.out.print("\u001B[33m"+"Y");
            }
            else if (guess.charAt(i)=='W'){
                System.out.print("W");
            }
            else if (guess.charAt(i)=='P'){
                System.out.print("\u001B[35m"+"P");
            }
            System.out.print("\u001B[0m");//reset colour
        }
    }

    /** This method allows the user to play against the computer by taking in guesses, storing them, returning a hint,
      * and checking if the user has won.
      * @param N/A
      * @return void
    **/
    public static void userGuess(PrintWriter output) throws IOException{
        ArrayList<Character> hiddenCode = createCode();
        ArrayList<String> guessHistory = new ArrayList<String>();
        ArrayList<String> clueHistory = new ArrayList<String>();

        for (int attempt = 0; attempt < TRIES; attempt++) {
            System.out.println("\nPlease enter your guess of " + SIZE + " characters from " + VALID_CHARS + ":");
            String guess = br.readLine().toUpperCase();

            while (!validGuess(guess)) {
                System.out.println("\nInvalid guess. Try again:");
                guess = br.readLine().toUpperCase();
            }

            guessHistory.add(guess);

            // Convert guess to a list of characters
            ArrayList<Character> guessList = new ArrayList<Character>();
            for (int i = 0; i < guess.length(); i++) {
                guessList.add(guess.charAt(i));
            }

            // Calculate feedback
            ArrayList<Character> clueList = findFullyCorrect(new ArrayList<Character>(hiddenCode), guessList);
            StringBuilder clue = new StringBuilder();
            for (int i = 0; i < clueList.size(); i++) {
                clue.append(clueList.get(i));
            }
            clueHistory.add(clue.toString());

            // Display guess and clues
            System.out.println("\nGuess history after round "+(attempt+1)+":");
            System.out.println("*********************************************");
            for (int i = 0; i < guessHistory.size(); i++) {
                if(i<9){//print an extra space for good form
                    System.out.print("Guess  "+(i+1)+": ");
                }
                else{
                    System.out.print("Guess "+(i+1)+": ");
                }
                printGuess(guessHistory.get(i));
                System.out.println(" | Clue: " + clueHistory.get(i));
            }

            // Check for win
            if (clue.toString().equals("bbbb")) { // 4 black pegs mean code is correct
                System.out.println("\nCongratulations, you have won!! You guessed the code in " + (attempt + 1) + " attempts.");
                saveGame(output, guessHistory,clueHistory, "user guess", "user");
                return;
            }
        }

        // If maximum attempts are reached
        System.out.println("\nI'm sorry, you have reached "+TRIES+" guesses and lost. The correct code was " + hiddenCode);
        saveGame(output, guessHistory,clueHistory, "user guess", "computer");
    }


    // Below are the computer guess methods //////////////////////////////////////////////////////////////////////////////

    /** This method allows the user to play against the computer by generating codes, allowing the user to enter the hint,
      * and then calculating the next best move depending on the difficulty level
      * @param N/A
      * @return void
    **/
    public static void computerGuess(PrintWriter output) throws IOException{
        ArrayList<String> allCurrentCodes = new ArrayList<String>();
        ArrayList<String> guessHistory = new ArrayList<String>();
        ArrayList<String> clueHistory = new ArrayList<String>();
        String code = "";
        createAllCodes(allCurrentCodes); //store every possible code in String arraylist

        System.out.println("\nAfter you have your code of size "+SIZE+" from the characters "+ VALID_CHARS+" ready, please press any key to continue:");
        br.readLine();
        for(int i = 0; i<TRIES ; i++){
            //COMPUTER GUESSING
            if(difficultyLevel.equals("1")){//easiest gamemode, completely random guesses ////////////////////////////////////////
                if(i<8){
                    code = simpleGuess(guessHistory);
                }
                else{
                    code = smartGuess(i, allCurrentCodes, guessHistory, clueHistory);
                    if(code.equals("")){
                        return;
                    }
                }

            } else if(difficultyLevel.equals("2")){///////////////////////////////////////////////////////////////////////
                if (i<6) {
                    code = simpleGuess(guessHistory); // First guess 
                } else {
                    code = smartGuess(i, allCurrentCodes, guessHistory, clueHistory);
                    if(code.equals("")){
                        return;
                    }
                }
            } else if (difficultyLevel.equals("3")) {//difficulty 3 ///////////////////////////////////////////////////////////////////////
                if (i<1) {
                    code = simpleGuess(guessHistory); // First guess 
                } else {
                    code = smartGuess(i, allCurrentCodes, guessHistory, clueHistory);
                    if(code.equals("")){
                        return;
                    }
                }
            }


            System.out.print("\nThe computer guessed: ");
            printGuess(code);
            guessHistory.add(code);
            String clue = userEntersHint();
            clueHistory.add(clue);


            //print out the current results in good format
            System.out.println("\nThe computer's guess history after round "+(i+1)+":");
            System.out.println("*********************************************");
            for(int j = 0; j<guessHistory.size(); j++){
                if(j<9){//print an extra space for good form
                    System.out.print("Guess  "+(j+1)+": ");
                }
                else{
                    System.out.print("Guess "+(j+1)+": ");

                }
                printGuess(guessHistory.get(j));
                System.out.println(" | Clue: " + clueHistory.get(j));
            }


            if(clueHistory.get(i).equals("bbbb")){
                System.out.println("\nThe computer has won after "+(i+1)+" guesses.");
                saveGame(output, guessHistory,clueHistory, "computer guess", "computer");
                return;
            }
        }

        System.out.println("\nCongratulations, you have won! The computer reached the maximum number of guesses.");
        saveGame(output, guessHistory,clueHistory, "computer guess", "user");
    }


    /** This method repeatedly generates a random code until it finds one that has not been guessed
      * @param ArrayList<String> guessHistory to compare with generated code
      * @return String code for the computer to guess
    **/
    public static String simpleGuess(ArrayList<String> guessHistory){
        String code;

        do{//repeatedly generate a random code that has not already been guessed
            code="";//clear code variable
            for(int j = 0; j<SIZE; j++){
                code=code+(VALID_CHARS.charAt(random.nextInt(VALID_CHARS.length())));

            }
        }while(guessHistory.contains(code));

        return code;
    }


/////////////////////////////////////////////////////////////////////////////////

    /** This method removes codes that are not possible from the list of possible codes
      * @param ArrayList<String> possible codes, String of the guess, String of the hint
      * @return ArrayList<String> after it has been modified
    **/
    public static ArrayList<String> eliminateInvalidCodes(ArrayList<String> allCurrentCodes, String guess, String hint) {
        ArrayList<String> currentCodesCopy = new ArrayList<String>();

        //store the contents of allCurrentCodes in currentCodesCopy
        for (int i = 0; i < allCurrentCodes.size(); i++) {
            currentCodesCopy.add(allCurrentCodes.get(i));
        }
        allCurrentCodes.clear();

        for (int i = 0; i < currentCodesCopy.size(); i++) {
            String possibleCode = currentCodesCopy.get(i);

            if (generateHint(possibleCode, guess).equals(hint)) {
                allCurrentCodes.add(possibleCode);
            }
        }
        return allCurrentCodes;
    }

    /** This method compares each hint generated from the computer's guess to the user's hint and eleminate the codes that do not match
      * @param String code and String guess
      * @return String hint
    **/
    public static String generateHint(String code, String guess) {
        ArrayList<Character> codeList = new ArrayList<Character>();
        ArrayList<Character> guessList = new ArrayList<Character>();

        for (int i = 0; i < code.length(); i++) {
            codeList.add(code.charAt(i));
        }
        for (int i = 0; i < code.length(); i++) {
            guessList.add(guess.charAt(i));
        }

        ArrayList<Character> fullyCorrect = findFullyCorrect(new ArrayList<Character>(codeList), new ArrayList<Character>(guessList));
        StringBuilder hint = new StringBuilder();
        for (int i = 0; i < fullyCorrect.size(); i++) {
            hint.append(fullyCorrect.get(i));
        }
        return hint.toString();
    }

    /** This method calls the methods required to determine the next best move
      * @param integer i to find the previous guess, ArrayList<String> of current possible codes, 
      *         ArrayList<String> guess history, ArrayList<String> clue history
      * @return best possible String code
    **/
    public static String smartGuess(int i, ArrayList<String> allCurrentCodes, ArrayList<String> guessHistory, ArrayList<String> clueHistory){
        // Narrow down possible codes based on previous guesses and hints
        if(i>0){
            allCurrentCodes = eliminateInvalidCodes(allCurrentCodes, guessHistory.get(i - 1), clueHistory.get(i - 1));
        }
        // If no possible codes remain, terminate
        if (allCurrentCodes.isEmpty()) {
            System.out.println("Error: No possible codes remain. Please double check the hints provided");
            return "";
        }

        // Choose the first code from the narrowed-down list
        return allCurrentCodes.get(0);
    }

/////////////////////////////////////////////////////////////////////////////////

    /** This method takes the user's hint and validates it 
      * @param N/A
      * @return String hint
    **/
    public static String userEntersHint() throws IOException{//Method to get user's hint as input
        String userHint="";
        boolean validInput = true;
        String input;
        int blackPegs=0;
        int whitePegs=0;

        do{
            validInput = true;

            System.out.println("\nPlease enter the number of black pegs");
            input=br.readLine();

            if(!("01234".contains(input)&&input.length()==1)){
                System.out.println("\nSorry, that is an invalid input. Please enter a single number from 0 to 4, inclusive");
                validInput = false;
            }
            else if (blackPegs!=4){//white pegs
                blackPegs = Integer.parseInt(input);

                do{
                    System.out.println("\nPlease enter the number of white pegs");
                    input=br.readLine();

                    if(!(input.length()==1 && ("01234".contains(input)) && Integer.parseInt(input)+blackPegs<=4)){
                        System.out.println("\nSorry, that is an invalid input. Keeping the number of black pegs in mind, please enter a single number from 0 to 4, inclusive");
                        validInput = false;
                    }

                }while(validInput == false);
                whitePegs = Integer.parseInt(input);
            }
            else{
                blackPegs = Integer.parseInt(input);
                whitePegs = 0; 
            }
        }while(validInput == false);//redo if the input was invalid


        for (int i = 0; i < blackPegs; i++){
            userHint = userHint + "b";
        }
        for (int i = 0; i < whitePegs; i++){
            userHint = userHint + "w";
        }
        return userHint;
    }

    /** This method generates every possible code
      * @param empty ArrayList<String> of all codes to be filled
      * @return void
    **/
    public static void createAllCodes(ArrayList<String> allCodes){ //Method to create all possible codes
        String Code =""; //capital C to diffrentiate from the variable "code"

        for(int i=0; i<6; i++){ // cycle through the letters GRBYOP
            Code = Character.toString(VALID_CHARS.charAt(i)); //add to code variable
            for(int j=0; j<6; j++){ //repeat for the second letter
                Code = Code +Character.toString(VALID_CHARS.charAt(j)); //cycle
                for(int k=0; k<6; k++){
                    Code = Code +Character.toString(VALID_CHARS.charAt(k)); //cycle
                    for(int l=0; l<6; l++){
                        Code = Code +Character.toString(VALID_CHARS.charAt(l)); //cycle
                        allCodes.add(Code);
                        Code = Code.substring(0, 3); //shave off the end
                    }
                    Code = Code.substring(0, 2);//shave off the end
                }
                Code = Code.substring(0, 1);//shave off the end
            }
        }
      }

    /** The main method asks the user for the gamemode and difficulty, starts the game, and asks
      * the user if they want to play again 
      * @param 
      * @return void
    **/
    public static void main(String[] args) throws Exception{

        File file = new File("GuessHistory.txt");
        PrintWriter output = new PrintWriter(file);
        Scanner input = new Scanner(file);

        //output instructions in good format
        System.out.println("---- Welcome to Code Breaker! ----"); //we can format this later
        System.out.println("In this game, one player will set a "+SIZE+" digit code from the characters "+VALID_CHARS+" while the other tries to guess it within "+TRIES+" tries. You can choose whether you or the computer guesses, and there will be three difficulties from easy, moderate, to difficult. Enjoy!");

        do{
          System.out.println("\n\nStarting a new game...");

          //USER INPUT--------------------------------------------------------------------------------
          //do-while loop to validate input
          do{
            System.out.println("\nWould you like the player (1) or computer (2) to guess?");
            gameMode = br.readLine(); //take input

            if(!(gameMode.equals("1")||gameMode.equals("2"))){
              System.out.println("Sorry, that is an invalid input. Please enter either 1 or 2");
            }
          }while(!(gameMode.equals("1")||gameMode.equals("2")));

          //do-while loop to validate input
          do{
            System.out.println("\nWould you like the difficulty to be easy (1), moderate (2), or difficult (3)?");
            difficultyLevel = br.readLine(); //take input

            if(!(difficultyLevel.equals("1")||difficultyLevel.equals("2")||difficultyLevel.equals("3"))){
              System.out.println("Sorry, that is an invalid input. Please enter either 1, 2, or 3");
            }
          }while(!(difficultyLevel.equals("1")||difficultyLevel.equals("2")||difficultyLevel.equals("3")));

          //START GAME--------------------------------------------------------------------------------
          if(gameMode.equals("1")){
            userGuess(output);
          }
          else{
            computerGuess(output);
          }

          //END GAME
            System.out.println("\nWould you like to start another game? (please enter y/yes to continue, any other key to exit the game:) ");
            continueGame = br.readLine(); //take input

        }while(continueGame.equalsIgnoreCase("yes")||continueGame.equalsIgnoreCase("y"));

        String seeHistory;
        output.close();
        //print game history
        System.out.println("\nThank you for playing Code Breaker! Would you like to see your game history? (y/yes to see)\n");
        seeHistory = br.readLine();
        if(seeHistory.equalsIgnoreCase("yes")||seeHistory.equalsIgnoreCase("y")){
            while(input.hasNextLine()){
                System.out.println(input.nextLine());
            }
        }
        input.close();
    }
}
