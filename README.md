# MemoryGame-FinalJavaProject
MEMORY GAME 

Jess Yardley, Mayer Davis 

We plan to make a classic game that requires you to remember the placement of a specific item. Historically this type of memory game would use shells and a ball or cups and a ball. Where you need to watch where the ball is being shuffled and then guess what shell or cup has the ball underneath.  

 

 
                 MemoryGame                   
--------------------------------------------- 
 - listeners: List<GameListener>             
 - slots: List<Card>                          
 - targetCard: Card                           
 - phase: GamePhase                           
 - imageCount: int                            
 - swapCount: int                             
 - correctGuesses: int                        
 - roundsPlayed: int                          
 - random: Random                             
--------------------------------------------- 
 + addListener(l: GameListener)               
 + removeListener(l: GameListener)            
 + setSwapCount(n: int)                       
 + startRound()                               
 + endMemorizePhase()                         
 + startShuffle()                             
 + shuffleAnimationFinished()              
 + guess(position: int): boolean              
 + reset()                                    
 + getPhase(): GamePhase                      
 + getCards(): List<Card>                     
 + getTargetCard(): Card                      
 + getTargetPosition(): int                   
 + getCorrectGuesses(): int                   
 + getRoundsPlayed(): int 

 

function startShuffle(): 
    // only allowed after the cards have been flipped face down 
    if phase is not HIDDEN: 
        throw error 
 
   swaps = empty list 
    previous = nothing 
 
  while swaps has fewer than swapCount items: 
 
  // 1. pick two random slots (0 to 4) 
      a = random number from 0 to 4 
      b = random number from 0 to 4 
 
  // 2. the two slots must be different 
      if a == b: 
          try again 
 
  // 3. don't undo the swap we just did 
  //    (swapping 1<->3 then 3<->1 would cancel out and waste a move) 
      if previous exists AND previous is the same pair of slots as (a, b): 
          try again 
 
   // 4. actually move the cards in the game's internal list 
       swap the cards at slots[a] and slots[b] 
 
  // 5. remember this swap so the UI can animate it 
     add Swap(a, b) to swaps 
     previous = Swap(a, b) 
 
  phase = SHUFFLING 
 
  // 6. tell the UI what happened, in order 
     for each listener: 
     listener.onShuffle(swaps) 

Example with 5 cards (A B C D E) and 3 swaps 

Start:            [A, B, C, D, E] 
 
Swap(0, 3):       [D, B, C, A, E] 
Swap(1, 4):       [D, E, C, A, B] 
Swap(2, 0):       [C, E, D, A, B] 
 
Listener receives: [Swap(0,3), Swap(1,4), Swap(2,0)] 
