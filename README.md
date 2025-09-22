# Codebreaker

Hello! This project is a simple recreation of the 50 year old board game [Mastermind](https://en.wikipedia.org/wiki/Mastermind_(board_game)). 

### Game Rules
* This is a single-player game: you may choose whether you or the computer guesses a 4-digit code.
* The code is created from the characters G, R, B, Y, W, and P, representing the colours green, red, blue, yellow, white, and purple.
* If a colour is in the correct spot, it will earn one black peg. If a colour is in the wrong spot but exists in the code, it will earn one white peg. For instance, the guess `RRGG` for the code `RWRR` will generate the hint `bw`.
* The goal of the game is to guess the code within ten tries.
* Please note that the computer will not ask for or record your code when it is guessing. I recommend you write it down or type it in after the "please enter any key to continue" prompt.

### Features
* The computer guesses using a modified version of Donald Knuth's five-guess minimax algorithm. Essentially,  it creates a set of every possible code and eliminates any code that would not generate the same hint (for instance, if a guess of `GGGG` generates the hint `b` for the code `GRRR`, all codes with more than one `G` will be eliminated
* The program uses file-reading to record all games similar to a receipt. You can see this after you choose not to restart after a game ends.
* There is input validation to avoid any runtime errors. Don't worry about typing in lowercase/uppercase.

### Running Locally
All code is contained within one file, so it should be able to run without much issue. However, some compilers may have issues with ANSI codes, which I used for text colours (I used VSC). To remove the colours, please find the method "printGuess" and change the print statements to only include the colour. For instance, `System.out.print("\u001B[32m"+"G");` becomes `System.out.print("G");`.
