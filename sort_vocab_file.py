from pathlib import Path

# Locate the vocabulary file relative to the terminal's current folder.
path = Path("planning/vocabulary.md")

# Read the file as a list of lines.
lines = path.read_text(encoding="utf-8").splitlines()

def sort_key(row):
    # Split the row into cells, excluding the outer pipes.
    cells = row.strip().split("|")[1:-1]
    term, kind = cells[:2]

    # Put empty template rows last, then sort by Type and Term.
    # casefold() makes sorting ignore capitalization.
    return (
        not bool(term.strip()),
        kind.strip().casefold(),
        term.strip().casefold(),
    )

# Keep the header and separator unchanged.
# Sort the remaining rows, skipping completely blank lines.
lines[2:] = sorted(
    (line for line in lines[2:] if line.strip()),
    key=sort_key,
)

# Save the sorted table with a newline at the end.
path.write_text("\n".join(lines) + "\n", encoding="utf-8")