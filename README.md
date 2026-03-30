The BasicKlondike class has been modified to extend AbstractKlondike for code reuse:

Key Changes:

Inheritance: Changed from standalone class to extends AbstractKlondike

Removed Duplicated Fields: Removed gameStarted, numPiles, numDraw fields

Removed Duplicated Methods: Removed common methods like createNewDeck(), getNumPiles(), getNumDraw(), 
getNumFoundations(), checkGameStarted(), checkGameNotStarted(), checkPileIndex(), checkFoundationIndex()
, validateDeckSize(), calculateScore(), refreshVisibleDrawCards()

Updated Constructor Now calls super() to initialize inherited fields 

Updated startGame: Calls super.checkGameNotStarted() and initializes inherited fields

Updated refreshVisibleDrawCards: Calls super.refreshVisibleDrawCards()
