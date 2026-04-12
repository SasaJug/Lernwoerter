import csv
import json

def convert_nomen(csv_file, json_file):
    nomen_list = []
    with open(csv_file, mode='r', encoding='utf-8') as f:
        reader = csv.reader(f)
        next(reader)  # This skips the header row (Wort, Artikel...)

        for i, row in enumerate(reader):
            if len(row) >= 3:
                nomen_list.append({
                    "id": f"nomen_{i+1:03}",
                    "word": row[0].strip(),
                    "category": "NOUN",
                    "article": row[1].strip(),
                    "plural": row[2].strip()
                })

    with open(json_file, 'w', encoding='utf-8') as f:
        json.dump({"words": nomen_list}, f, ensure_ascii=False, indent=2)
    print(f"Created {json_file} with {len(nomen_list)} entries.")

# To run it:
convert_nomen('nomen.csv', 'nomen.json')