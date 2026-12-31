# Adventure (Java)
A text-based adventure game in Java with scene image display and resizing support.

## Background & Extensions
- Based on a text-based adventure assignment originally designed by Eric Roberts (Stanford University), covering file input, data structure design, and generics.
- Extended by me with custom scene illustrations, image loading/resizing UI support, and minor edits to a course-provided sample dataset (`tinydata` derivative).

## Setup & Usage
1. Place scene images under `images/` (or update the path handling in code).
2. Run the main class with your data file.

## Image Generation Setup
Scene illustrations are generated dynamically, so this repository is not runnable out of the box without your own configuration.

- **Endpoint / Link:** Configure your own ChatGPT/OpenAI endpoint or link as needed (excluded from this repository).
- **API Key:** Set your `OPENAI_API_KEY` in `ImageGenerator` (around line 18), or ideally load it via an environment variable instead of hardcoding it.
- **Billing:** Image generation requires a paid OpenAI/API account with available credits.

