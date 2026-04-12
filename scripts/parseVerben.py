import csv
import json

def convert_verben(csv_file, json_file):
    verben_list = []
    with open(csv_file, mode='r', encoding='utf-8') as f:
        reader = csv.reader(f)
        next(reader)  # Überspringt die Kopfzeile

        for i, row in enumerate(reader):
            if len(row) >= 10:
                # Default auxiliary verb to "habe", can be overridden in JSON if needed
                auxiliary_verb = "habe"
                # Check if CSV has auxiliary verb column (11th column, index 10)
                if len(row) >= 11 and row[10].strip():
                    auxiliary_verb = row[10].strip()
                
                verben_list.append({
                    "id": f"verb_{i+1:03}",
                    "word": row[0].strip(),
                    "category": "VERB",
                    "tenses": {
                        "praesens": {
                            "ich": row[1].strip(),
                            "du": row[2].strip(),
                            "er_sie_es": row[3].strip(),
                            "wir": row[4].strip(),
                            "ihr": row[5].strip(),
                            "sie_Sie": row[6].strip()
                        },
                        "praeteritum_ich": row[7].strip(),
                        "partizip_II": row[8].strip(),
                        "futur_I_ich": f"werde {row[9].strip()}",
                        "auxiliaryVerb": auxiliary_verb
                    }
                })

    with open(json_file, 'w', encoding='utf-8') as f:
        json.dump({"words": verben_list}, f, ensure_ascii=False, indent=2)
    print(f"Datei {json_file} erfolgreich mit {len(verben_list)} Verben erstellt.")

convert_verben('verben.csv', 'verben.json')