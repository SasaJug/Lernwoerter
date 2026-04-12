import csv
import json

def convert_sonstiges(csv_file, json_file):
    misc_list = []
    with open(csv_file, mode='r', encoding='utf-8') as f:
        reader = csv.reader(f)
        next(reader)  # Überspringt "Wort, Datum, Wortart"

        for i, row in enumerate(reader):
            if len(row) >= 3:
                misc_list.append({
                    "id": f"misc_{i+1:03}",
                    "word": row[0].strip(),
                    "category": row[2].strip().upper()
                })

    with open(json_file, 'w', encoding='utf-8') as f:
        json.dump({"words": misc_list}, f, ensure_ascii=False, indent=2)
    print(f"Datei {json_file} erfolgreich mit {len(misc_list)} Einträgen erstellt.")

convert_sonstiges('sonstiges.csv', 'sonstiges.json')