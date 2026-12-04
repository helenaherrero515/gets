"""Generates app/src/main/assets/word_pairs.json from the table below.

Edit WORDS, bump VERSION, run `python tools/build_word_pairs.py`, commit both files.
IDs are <category>-<nnn> by position: only append to a category's list, never reorder,
so IDs stay stable for game history. Target for v1.0: >= 300 pairs (docs/implementation-plan.md §7).
"""
import json
import pathlib

VERSION = 1

CATEGORIES = [
    ("food", "Food"),
    ("animals", "Animals"),
    ("places", "Places"),
    ("technology", "Technology"),
    ("sports", "Sports"),
    ("entertainment", "Movies and Entertainment"),
    ("household", "Household Objects"),
    ("professions", "Professions"),
    ("transportation", "Transportation"),
    ("school", "School and Education"),
    ("nature", "Nature"),
    ("filipino", "Filipino Culture"),
    ("mixed", "Random Mixed Words"),
]

E, N, H = "EASY", "NORMAL", "HARD"

# (main word for civilians, imposter word, difficulty)
WORDS = {
    "food": [
        ("Apple", "Orange", E), ("Pizza", "Burger", E), ("Coffee", "Tea", E), ("Ice Cream", "Frozen Yogurt", N),
        ("Pancake", "Waffle", N), ("Sushi", "Sashimi", H), ("Noodles", "Spaghetti", N), ("Bread", "Cake", E),
        ("Jollibee", "McDonald's", N), ("Chocolate", "Caramel", N), ("Honey", "Syrup", H), ("Fried Chicken", "Chicken Nuggets", N),
    ],
    "animals": [
        ("Lion", "Tiger", E), ("Cat", "Dog", E), ("Dolphin", "Shark", N), ("Eagle", "Hawk", H),
        ("Frog", "Toad", H), ("Horse", "Donkey", N), ("Butterfly", "Moth", N), ("Crocodile", "Alligator", H),
        ("Chicken", "Duck", E), ("Rabbit", "Hamster", N),
    ],
    "places": [
        ("Beach", "Island", N), ("Hospital", "Clinic", N), ("Library", "Bookstore", N), ("Airport", "Train Station", E),
        ("Mall", "Market", E), ("Church", "Temple", H), ("Park", "Garden", N), ("Hotel", "Hostel", H),
        ("Cinema", "Theater", N), ("Mountain", "Volcano", N),
    ],
    "technology": [
        ("Laptop", "Desktop", E), ("Phone", "Tablet", E), ("Facebook", "Instagram", N), ("Headphones", "Earbuds", N),
        ("Keyboard", "Piano", H), ("Wi-Fi", "Bluetooth", N), ("Email", "Text Message", N), ("Camera", "Webcam", N),
        ("Robot", "Drone", H), ("Printer", "Scanner", N),
    ],
    "sports": [
        ("Football", "Basketball", E), ("Tennis", "Badminton", N), ("Boxing", "Wrestling", N), ("Swimming", "Diving", H),
        ("Volleyball", "Sepak Takraw", H), ("Chess", "Checkers", N), ("Running", "Walking", E), ("Golf", "Billiards", N),
        ("Skateboarding", "Surfing", H), ("Baseball", "Cricket", H),
    ],
    "entertainment": [
        ("Movie", "TV Series", E), ("Superman", "Batman", E), ("Concert", "Festival", N), ("Karaoke", "Videoke", H),
        ("Cartoon", "Anime", N), ("Magician", "Clown", N), ("Netflix", "YouTube", N), ("Horror", "Thriller", H),
        ("Guitar", "Ukulele", N), ("Singer", "Rapper", N),
    ],
    "household": [
        ("Spoon", "Fork", E), ("Pillow", "Blanket", E), ("Chair", "Sofa", N), ("Broom", "Mop", N),
        ("Refrigerator", "Freezer", H), ("Toothbrush", "Comb", N), ("Electric Fan", "Aircon", N), ("Mirror", "Window", N),
        ("Candle", "Flashlight", N), ("Bucket", "Basin", H),
    ],
    "professions": [
        ("Doctor", "Nurse", E), ("Teacher", "Professor", N), ("Chef", "Baker", N), ("Police", "Security Guard", N),
        ("Pilot", "Flight Attendant", N), ("Lawyer", "Judge", H), ("Engineer", "Architect", H), ("Farmer", "Fisherman", N),
        ("Dentist", "Barber", N), ("Actor", "Model", N),
    ],
    "transportation": [
        ("Car", "Taxi", E), ("Bus", "Train", E), ("Airplane", "Helicopter", N), ("Bicycle", "Motorcycle", E),
        ("Boat", "Ship", N), ("Jeepney", "Tricycle", N), ("Subway", "Monorail", H), ("Rocket", "Satellite", H),
        ("Truck", "Van", N), ("Scooter", "Skateboard", N),
    ],
    "school": [
        ("Pencil", "Pen", E), ("Notebook", "Textbook", E), ("Math", "Science", N), ("Exam", "Quiz", N),
        ("Principal", "Guidance Counselor", H), ("Backpack", "Lunchbox", N), ("Recess", "Lunch Break", N), ("Graduation", "Prom", N),
        ("Blackboard", "Whiteboard", N), ("Homework", "Project", N),
    ],
    "nature": [
        ("Sun", "Moon", E), ("Rain", "Snow", E), ("River", "Lake", N), ("Forest", "Jungle", N),
        ("Rose", "Tulip", N), ("Typhoon", "Tornado", H), ("Rainbow", "Sunset", N), ("Earthquake", "Landslide", H),
        ("Star", "Planet", N), ("Desert", "Savanna", H),
    ],
    "filipino": [
        ("Adobo", "Sinigang", N), ("Jeepney", "Kalesa", N), ("Halo-Halo", "Mais con Yelo", N), ("Balut", "Penoy", H),
        ("Sari-Sari Store", "Carinderia", N), ("Tinikling", "Cariñosa", H), ("Fiesta", "Noche Buena", N), ("Lechon", "Lechon Kawali", H),
        ("Bayanihan", "Pakikisama", H), ("Barong", "Baro't Saya", N), ("Pandesal", "Ensaymada", N), ("Taho", "Sago't Gulaman", N),
    ],
    "mixed": [
        ("Birthday", "Anniversary", N), ("Ghost", "Vampire", N), ("King", "Queen", E), ("Gold", "Silver", E),
        ("Map", "Compass", N), ("Ring", "Necklace", N), ("Dream", "Nightmare", N), ("Pirate", "Ninja", N),
        ("Umbrella", "Raincoat", N), ("Wedding", "Engagement", H),
    ],
}


def main() -> None:
    known = {cid for cid, _ in CATEGORIES}
    assert set(WORDS) <= known, set(WORDS) - known
    pairs = []
    for cid, _ in CATEGORIES:
        for i, (main_word, imposter_word, difficulty) in enumerate(WORDS.get(cid, []), start=1):
            assert main_word.lower() != imposter_word.lower(), main_word
            pairs.append({
                "id": f"{cid}-{i:03d}",
                "mainWord": main_word,
                "imposterWord": imposter_word,
                "categoryId": cid,
                "difficulty": difficulty,
            })
    data = {
        "version": VERSION,
        "categories": [{"id": cid, "name": name} for cid, name in CATEGORIES],
        "pairs": pairs,
    }
    out = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/word_pairs.json"
    out.write_text(json.dumps(data, ensure_ascii=False, indent=1) + "\n", encoding="utf-8", newline="\n")
    print(f"wrote {len(pairs)} pairs in {len(CATEGORIES)} categories -> {out}")


if __name__ == "__main__":
    main()
