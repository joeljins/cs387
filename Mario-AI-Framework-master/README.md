You're at the basic generator stage. It can generate terrain sections, but there are still some things to implement before it meets your assignment requirements.

Here's your remaining checklist, in priority order.

1. Complete the basic generator

Generate flat sections.

Generate gap sections.

Generate hill sections.

Generate enemy sections.

Initialize Random.

Clear the map before generation.

Include all four section types in the random selection.

Place the Mario exit correctly.

Ensure the starting area is safe.
2. Make levels playable
   This is probably the most important part.


Make sure gaps are small enough to jump across.

Ensure hills don't create impossible jumps.

Prevent enemies from spawning inside blocks or gaps.

Ensure there is a continuous reachable path to the exit.

Test generated levels by actually playing them or using an agent.
3. Improve variety and difficulty

Randomize enemy placement.

Add pipes and collectible coins.

Vary section widths.

Gradually increase difficulty throughout the level.

Add rules to prevent unfair obstacle combinations.
4. Save generated levels
   Your assignment requires at least 20 generated levels.


Generate 20 different levels.

Save them as .txt files.

Put them in levels/YourTeamName/.

Verify that the engine can load every file.
5. Project submission

Create a GitHub repository.

Write a README explaining setup and execution.

Document your algorithm.

Explain how to reproduce your experiments.

Write the 1–2 page project description.

Prepare your 4–5 minute presentation.
What I would do next
Don't implement everything at once. Follow this order:

Get your current generator compiling and producing levels.

Test whether the levels are playable.

Fix terrain and gap generation.

Add enemies, coins, and pipes.

Add difficulty progression.

Generate your 20 final levels.

One important recommendation: Don't focus on adding lots of different objects yet. Your biggest priority is making sure the terrain produces consistently playable levels.