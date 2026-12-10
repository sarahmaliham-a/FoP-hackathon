# FSKTM: The Last Exit

Fire-evacuation decision game for the FOP hackathon (Track: Campus Life & Student
Services). Java backend + HTML/CSS/JS frontend.

## How to run

Requires JDK 11+ (no external libraries).

### Quick way (Windows)

Double-click **`start.bat`** — it starts the backend (port 8000) and the
frontend (port 8080), then opens the game in your browser automatically.

> Do this **every time the laptop has been restarted/shut down** — the
> backend is not a permanent service, so it does not survive a restart.
> Keep the two windows that open open while playing; closing them stops
> the server again.

### Manual way (any OS)

1. Compile the backend (from the project root):

   ```
   javac -encoding UTF-8 -d backend backend/fsktm/*.java
   ```

2. Start the backend server (listens on http://localhost:8000):

   ```
   java -cp backend fsktm.GameApp
   ```

3. Serve the frontend on another port (e.g. 8080):

   ```
   python -m http.server 8080
   ```

4. Open http://localhost:8080/index.html in a browser and play.

Note: you can still play with the backend down — the game falls back to
offline mode (progress is just not saved to the server and the AI helper
gives built-in tips instead of LLM answers).

Data files live in `data/`: `challenges.txt`, `inspectables.txt`,
`sessions.txt` (unfinished runs) and `completions.txt` (finished runs).
Delete `sessions.txt` to clear saved progress.

- `start.bat` — one-click launcher for Windows (backend + frontend + browser).

## Structure

- `backend/fsktm/` — all Java sources; entry point is `GameApp`.
- `index.html`, `style.css`, `script.js` — frontend; all game logic (answer
  checking, feedback, resume) is handled by the Java backend.
- `data/` — text-file storage (loaded/saved by the backend).
