# FSKTM: The Last Exit

Fire-evacuation decision game for the FOP hackathon (Track: Campus Life & Student
Services). Java backend + HTML/CSS/JS frontend.

## How to run

Requires JDK 11+ (no external libraries).

1. Compile the backend (from the project root):

   ```
   javac -encoding UTF-8 -d out backend/fsktm/*.java
   ```

2. Start the backend server (listens on http://localhost:8000):

   ```
   java -cp out fsktm.GameApp
   ```

3. Serve the frontend on another port (e.g. 5500):

   ```
   python -m http.server 5500
   ```

4. Open http://localhost:5500/index.html in a browser and play.

Data files live in `data/`: `challenges.txt`, `inspectables.txt`,
`sessions.txt` (unfinished runs, enables resume after restart) and
`completions.txt` (finished runs). Delete `sessions.txt` to clear saved
progress.

## Structure

- `backend/fsktm/` — all Java sources; entry point is `GameApp`.
- `index.html`, `style.css`, `script.js` — frontend; all game logic (answer
  checking, feedback, resume) is handled by the Java backend.
- `data/` — text-file storage (loaded/saved by the backend).
