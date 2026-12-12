# Warcaby - diagramy sekwencji UML

## 1. Dołączenie do gry

```mermaid
%%{init: {"theme":"dark","sequence":{"mirrorActors":false,"actorMargin":22,"width":98,"height":30,"messageMargin":12,"actorFontSize":14,"messageFontSize":13,"activationWidth":9,"useMaxWidth":true}}}%%
sequenceDiagram
    participant W as white: GameClient
    participant S as :GameServer
    participant B as black: GameClient

    W-)S: TCP (12345)
    activate S
    S-)W: WAIT
    B-)S: TCP (12345)
    S-)W: COLOR WHITE
    S-)B: COLOR BLACK
    S-)W: STATE WHITE ...
    S-)B: STATE WHITE ...
    deactivate S
```

Serwer przyjmuje dwóch graczy, przypisuje im kolory i przesyła początkowy stan planszy. Dla czytelności pominięto pośredniczące obiekty ClientHandler.

## 2. Wykonanie poprawnego ruchu

```mermaid
%%{init: {"theme":"dark","sequence":{"mirrorActors":false,"actorMargin":22,"width":98,"height":30,"messageMargin":12,"actorFontSize":14,"messageFontSize":13,"activationWidth":9,"useMaxWidth":true}}}%%
sequenceDiagram
    participant H as :ClientHandler
    participant S as :GameServer
    participant P as Protocol
    participant G as :Game
    participant V as :MoveValidator
    participant B as :Board

    H->>+S: handleMove(this, message)
    S->>+P: parseMove(message)
    P-->>-S: move
    S->>+G: play(color, move)
    G->>+V: isValid(board, move, color)
    V-->>-G: true
    G->>+B: applyMove(move)
    deactivate B
    G->>G: Zmiana tury
    G-->>-S: SUCCESS
    S->>+P: formatState(snapshot, turn)
    P-->>-S: state
    S->>S: broadcast(state)
    deactivate S
```

Serwer sprawdza poprawność ruchu, aktualizuje planszę i zmienia turę. Przed formatState() pobiera stan planszy oraz aktualną turę z Game. Metoda broadcast() przesyła nowy stan obu graczom.

## 3. Odrzucenie ruchu

```mermaid
%%{init: {"theme":"dark","sequence":{"mirrorActors":false,"actorMargin":22,"width":98,"height":30,"messageMargin":12,"actorFontSize":14,"messageFontSize":13,"activationWidth":9,"useMaxWidth":true}}}%%
sequenceDiagram
    participant H as :ClientHandler
    participant S as :GameServer
    participant P as Protocol
    participant G as :Game

    H->>+S: handleMove(this, message)
    S->>P: parseMove(message)

    alt Błędny format
        P-->>S: IllegalArgumentException
        S->>H: send(ERROR Invalid move format)
    else Poprawny format
        P-->>S: move
        S->>+G: play(color, move)
        G-->>-S: NOT_YOUR_TURN / INVALID_MOVE
        S->>H: send(ERROR ...)
    end

    deactivate S
```

W przypadku odrzucenia ruchu serwer informuje gracza o błędzie. Plansza i aktualna tura pozostają bez zmian.

## 4. Rozłączenie gracza

```mermaid
%%{init: {"theme":"dark","sequence":{"mirrorActors":false,"actorMargin":22,"width":98,"height":30,"messageMargin":12,"actorFontSize":14,"messageFontSize":13,"activationWidth":9,"useMaxWidth":true}}}%%
sequenceDiagram
    participant H2 as black: ClientHandler
    participant S as :GameServer
    participant H1 as white: ClientHandler

    H2->>+S: disconnect(this)
    S->>S: finished = true
    S->>H1: send(ERROR Opponent disconnected)
    S->>H1: close()
    S->>H2: close()
    S->>S: Zamknięcie ServerSocket
    deactivate S
```

Serwer informuje pozostałego gracza o rozłączeniu przeciwnika, jeśli połączenie nadal na to pozwala, i kończy sesję.
