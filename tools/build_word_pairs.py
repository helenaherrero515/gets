"""Generates app/src/main/assets/word_pairs.json from the table below.

Edit WORDS, bump VERSION, run `python tools/build_word_pairs.py`, commit both files.
IDs are <category>-<nnn> by position: only append to a category's list, never reorder,
so IDs stay stable for game history. Target for v1.0: >= 300 pairs (docs/implementation-plan.md §7).
"""
import json
import pathlib

VERSION = 2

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
    ("memes", "Pinoy Memes & Internet Humor"),
    ("mixed", "Random Mixed Words"),
]

E, N, H = "EASY", "NORMAL", "HARD"

# (main word for civilians, imposter word, difficulty)
WORDS = {
    "food": [
        ("Apple", "Orange", E), ("Pizza", "Burger", E), ("Coffee", "Tea", E), ("Ice Cream", "Frozen Yogurt", N),
        ("Pancake", "Waffle", N), ("Sushi", "Sashimi", H), ("Noodles", "Spaghetti", N), ("Bread", "Cake", E),
        ("Jollibee", "McDonald's", N), ("Chocolate", "Caramel", N), ("Honey", "Syrup", H), ("Fried Chicken", "Chicken Nuggets", N),
        # v2 additions
        ("Milk Tea", "Coffee Jelly", N), ("Donut", "Bagel", N), ("Hotdog", "Sausage", E), ("Fries", "Chips", E),
        ("Ketchup", "Banana Ketchup", H), ("Mango", "Papaya", E), ("Watermelon", "Melon", E), ("Steak", "Pork Chop", N),
        ("Shawarma", "Burrito", N), ("Ramen", "Pho", H), ("Cookies", "Brownies", N), ("Soup", "Stew", H),
    ],
    "animals": [
        ("Lion", "Tiger", E), ("Cat", "Dog", E), ("Dolphin", "Shark", N), ("Eagle", "Hawk", H),
        ("Frog", "Toad", H), ("Horse", "Donkey", N), ("Butterfly", "Moth", N), ("Crocodile", "Alligator", H),
        ("Chicken", "Duck", E), ("Rabbit", "Hamster", N),
        # v2 additions
        ("Monkey", "Gorilla", E), ("Penguin", "Seal", N), ("Owl", "Bat", N), ("Snake", "Eel", N),
        ("Bee", "Wasp", H), ("Carabao", "Cow", N), ("Octopus", "Squid", N), ("Spider", "Scorpion", N),
        ("Turtle", "Tortoise", H), ("Parrot", "Pigeon", N), ("Goat", "Sheep", E), ("Mosquito", "Fly", E),
    ],
    "places": [
        ("Beach", "Island", N), ("Hospital", "Clinic", N), ("Library", "Bookstore", N), ("Airport", "Train Station", E),
        ("Mall", "Market", E), ("Church", "Temple", H), ("Park", "Garden", N), ("Hotel", "Hostel", H),
        ("Cinema", "Theater", N), ("Mountain", "Volcano", N),
        # v2 additions
        ("Restaurant", "Fast Food", N), ("Gym", "Spa", N), ("Office", "Coworking Space", H), ("Zoo", "Aquarium", E),
        ("Bank", "ATM", N), ("Palengke", "Supermarket", N), ("Bakery", "Café", N), ("Prison", "Police Station", N),
        ("Resort", "Water Park", N), ("Museum", "Art Gallery", H), ("Cemetery", "Funeral Parlor", N), ("Barbershop", "Salon", E),
    ],
    "technology": [
        ("Laptop", "Desktop", E), ("Phone", "Tablet", E), ("Facebook", "Instagram", N), ("Headphones", "Earbuds", N),
        ("Keyboard", "Piano", H), ("Wi-Fi", "Bluetooth", N), ("Email", "Text Message", N), ("Camera", "Webcam", N),
        ("Robot", "Drone", H), ("Printer", "Scanner", N),
        # v2 additions
        ("TikTok", "Instagram Reels", N), ("Messenger", "Viber", N), ("Smartwatch", "Fitness Band", H), ("Charger", "Power Bank", E),
        ("Mouse", "Trackpad", N), ("Google", "ChatGPT", N), ("Selfie Stick", "Tripod", N), ("USB", "SD Card", N),
        ("Game Console", "Gaming PC", N), ("GCash", "Maya", N), ("Smart TV", "Projector", N), ("Password", "PIN", E),
    ],
    "sports": [
        ("Football", "Basketball", E), ("Tennis", "Badminton", N), ("Boxing", "Wrestling", N), ("Swimming", "Diving", H),
        ("Volleyball", "Sepak Takraw", H), ("Chess", "Checkers", N), ("Running", "Walking", E), ("Golf", "Billiards", N),
        ("Skateboarding", "Surfing", H), ("Baseball", "Cricket", H),
        # v2 additions
        ("Bowling", "Darts", N), ("Arnis", "Fencing", H), ("Karate", "Taekwondo", N), ("Marathon", "Triathlon", H),
        ("Yoga", "Pilates", H), ("Cycling", "Spinning", N), ("Table Tennis", "Pickleball", N), ("Weightlifting", "CrossFit", H),
        ("Mobile Legends", "Dota", N), ("Referee", "Coach", N), ("Medal", "Trophy", E), ("Sabong", "Horse Racing", H),
    ],
    "entertainment": [
        ("Movie", "TV Series", E), ("Superman", "Batman", E), ("Concert", "Festival", N), ("Karaoke", "Videoke", H),
        ("Cartoon", "Anime", N), ("Magician", "Clown", N), ("Netflix", "YouTube", N), ("Horror", "Thriller", H),
        ("Guitar", "Ukulele", N), ("Singer", "Rapper", N),
        # v2 additions
        ("Darna", "Wonder Woman", N), ("Teleserye", "K-Drama", N), ("Podcast", "Radio", N), ("Spider-Man", "Ant-Man", N),
        ("Disney", "Pixar", H), ("Popcorn", "Nachos", E), ("Comedian", "Host", N), ("Talent Show", "Reality Show", N),
        ("Vlogger", "Streamer", N), ("Zombie", "Mummy", E), ("K-Pop", "P-Pop", N), ("Eat Bulaga", "It's Showtime", N),
    ],
    "household": [
        ("Spoon", "Fork", E), ("Pillow", "Blanket", E), ("Chair", "Sofa", N), ("Broom", "Mop", N),
        ("Refrigerator", "Freezer", H), ("Toothbrush", "Comb", N), ("Electric Fan", "Aircon", N), ("Mirror", "Window", N),
        ("Candle", "Flashlight", N), ("Bucket", "Basin", H),
        # v2 additions
        ("Plate", "Bowl", E), ("Rice Cooker", "Air Fryer", N), ("Towel", "Bathrobe", N), ("Curtain", "Blinds", H),
        ("Kettle", "Thermos", N), ("Tabo", "Bidet", N), ("Remote Control", "Game Controller", N), ("Bed", "Hammock", N),
        ("Lamp", "Chandelier", N), ("Washing Machine", "Dishwasher", N), ("Scissors", "Knife", E), ("Walis Tingting", "Walis Tambo", H),
    ],
    "professions": [
        ("Doctor", "Nurse", E), ("Teacher", "Professor", N), ("Chef", "Baker", N), ("Police", "Security Guard", N),
        ("Pilot", "Flight Attendant", N), ("Lawyer", "Judge", H), ("Engineer", "Architect", H), ("Farmer", "Fisherman", N),
        ("Dentist", "Barber", N), ("Actor", "Model", N),
        # v2 additions
        ("Firefighter", "Rescuer", N), ("Programmer", "Hacker", N), ("Jeepney Driver", "Tricycle Driver", N), ("Call Center Agent", "Virtual Assistant", H),
        ("Photographer", "Videographer", N), ("Mayor", "Barangay Captain", H), ("Waiter", "Bartender", N), ("Carpenter", "Mason", H),
        ("Veterinarian", "Pet Groomer", N), ("Tindera", "Cashier", N), ("Scientist", "Inventor", N), ("Delivery Rider", "Courier", N),
    ],
    "transportation": [
        ("Car", "Taxi", E), ("Bus", "Train", E), ("Airplane", "Helicopter", N), ("Bicycle", "Motorcycle", E),
        ("Boat", "Ship", N), ("Jeepney", "Tricycle", N), ("Subway", "Monorail", H), ("Rocket", "Satellite", H),
        ("Truck", "Van", N), ("Scooter", "Skateboard", N),
        # v2 additions
        ("Grab", "Angkas", N), ("Pedicab", "Kuliglig", H), ("Ambulance", "Fire Truck", E), ("Cruise Ship", "Ferry", N),
        ("Bangka", "Kayak", N), ("Hot Air Balloon", "Blimp", H), ("Elevator", "Escalator", E), ("Jet Ski", "Speedboat", N),
        ("Bullet Train", "LRT", N), ("Tank", "Armored Car", H), ("Cable Car", "Zipline", N), ("Wheelchair", "Stroller", N),
    ],
    "school": [
        ("Pencil", "Pen", E), ("Notebook", "Textbook", E), ("Math", "Science", N), ("Exam", "Quiz", N),
        ("Principal", "Guidance Counselor", H), ("Backpack", "Lunchbox", N), ("Recess", "Lunch Break", N), ("Graduation", "Prom", N),
        ("Blackboard", "Whiteboard", N), ("Homework", "Project", N),
        # v2 additions
        ("Crayons", "Markers", E), ("Ruler", "Protractor", N), ("Field Trip", "Camping", N), ("Report Card", "Diploma", N),
        ("Uniform", "PE Shirt", N), ("Classroom", "Laboratory", N), ("History", "Geography", N), ("Scholarship", "Allowance", H),
        ("Thesis", "Research Paper", H), ("Recitation", "Reporting", H), ("Cheating", "Copying", N), ("Eraser", "Correction Tape", E),
    ],
    "nature": [
        ("Sun", "Moon", E), ("Rain", "Snow", E), ("River", "Lake", N), ("Forest", "Jungle", N),
        ("Rose", "Tulip", N), ("Typhoon", "Tornado", H), ("Rainbow", "Sunset", N), ("Earthquake", "Landslide", H),
        ("Star", "Planet", N), ("Desert", "Savanna", H),
        # v2 additions
        ("Ocean", "Sea", H), ("Cloud", "Fog", N), ("Thunder", "Lightning", E), ("Coconut Tree", "Palm Tree", H),
        ("Waterfall", "Spring", N), ("Cave", "Tunnel", N), ("Sunflower", "Daisy", N), ("Coral Reef", "Seaweed", N),
        ("Bamboo", "Rattan", H), ("Hill", "Cliff", N), ("Mango Tree", "Acacia", H), ("Wind", "Storm", E),
    ],
    "filipino": [
        ("Adobo", "Sinigang", N), ("Jeepney", "Kalesa", N), ("Halo-Halo", "Mais con Yelo", N), ("Balut", "Penoy", H),
        ("Sari-Sari Store", "Carinderia", N), ("Tinikling", "Cariñosa", H), ("Fiesta", "Noche Buena", N), ("Lechon", "Lechon Kawali", H),
        ("Bayanihan", "Pakikisama", H), ("Barong", "Baro't Saya", N), ("Pandesal", "Ensaymada", N), ("Taho", "Sago't Gulaman", N),
        # v2 additions
        ("Kare-Kare", "Dinuguan", N), ("Sinulog", "Ati-Atihan", H), ("Simbang Gabi", "Misa de Gallo", H), ("Pancit", "Lomi", N),
        ("Bahay Kubo", "Bahay na Bato", N), ("Sipa", "Patintero", N), ("Tumbang Preso", "Piko", N), ("Mano Po", "Beso-Beso", N),
        ("Kuya", "Ate", E), ("Lola", "Tita", E), ("Pasalubong", "Balikbayan Box", N), ("Kwek-Kwek", "Fishball", N),
    ],
    # Pinoy internet slang and viral catchphrases (2015–2026). Words only — no images, no private people.
    "memes": [
        ("Marites", "Chismosa", N), ("Charot", "Joke Lang", N), ("Sana All", "Edi Wow", N), ("Lodi", "Werpa", N),
        ("Petmalu", "Malupet", H), ("Bes", "Mars", N), ("Gigil", "Kilig", N), ("Ghosting", "Seenzone", N),
        ("Tito of Manila", "Tita of Manila", E), ("Rizz", "Aura", N), ("6-7", "Skibidi", N), ("What Haffen Vela", "Mahiya Naman Kayo", N),
        ("Okay Na 'To", "Pwede Na 'Yan", H), ("Bigla Kang Sumakses", "Glow Up", N), ("Organic Encounter", "Meet-Cute", H), ("Walang Kanin", "Unli Rice", N),
        ("OA", "Pabebe", N), ("Multo", "Mundo", N), ("Crashing Out", "Locking In", N), ("Delulu", "Assumera", N),
        ("Pak Ganern", "Bongga", N), ("Jejemon", "Conyo", N), ("Mema", "Epal", N), ("Hugot", "Banat", N),
        ("Sabaw", "Lutang", N), ("Kanal Humor", "Dark Humor", H), ("Petsa de Peligro", "Sweldo", N), ("Ninong", "Ninang", E),
        ("Shookt", "Nganga", H), ("Clock It", "Slay", N), ("Beshie", "Bestie", H), ("Accla", "Mhie", H),
        ("Lowkey", "Highkey", N), ("Tropa", "Barkada", H), ("Ayuda", "Balato", N), ("Kape Muna", "Tulog Muna", N),
    ],
    "mixed": [
        ("Birthday", "Anniversary", N), ("Ghost", "Vampire", N), ("King", "Queen", E), ("Gold", "Silver", E),
        ("Map", "Compass", N), ("Ring", "Necklace", N), ("Dream", "Nightmare", N), ("Pirate", "Ninja", N),
        ("Umbrella", "Raincoat", N), ("Wedding", "Engagement", H),
        # v2 additions
        ("Angel", "Fairy", N), ("Superhero", "Villain", E), ("Diamond", "Pearl", N), ("Crown", "Tiara", N),
        ("Treasure", "Lottery", H), ("Mask", "Costume", N), ("Alien", "Astronaut", N), ("Mermaid", "Dolphin", N),
        ("Secret", "Lie", H), ("Gift", "Surprise", N), ("Wish", "Prayer", H), ("Bomb", "Fireworks", N),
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
