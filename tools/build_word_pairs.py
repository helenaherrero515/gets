"""Generates app/src/main/assets/word_pairs.json from the table below.

Edit WORDS, bump VERSION, run `python tools/build_word_pairs.py`, commit both files.
IDs are <category>-<nnn> by position: only append to a category's list, never reorder,
so IDs stay stable for game history. Each entry is (main word, clue word, difficulty). Target for v1.0: >= 300 pairs (docs/implementation-plan.md §7).
"""
import json
import pathlib

VERSION = 3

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

# (main word for civilians, clue word for imposters, difficulty).
# A clue hints at the main word without giving it away (Apple -> Orchard); Hard clues are vaguer.
# Every word is used once across the whole list. See docs/adr/0005-imposter-knows-role-and-gets-clue-word.md.
WORDS = {
    "food": [
        ('Apple', 'Orchard', E), ('Pizza', 'Slice', E), ('Coffee', 'Morning', E), ('Ice Cream', 'Cone', N),
        ('Pancake', 'Syrup', N), ('Sushi', 'Seaweed', H), ('Noodles', 'Slurp', N), ('Bread', 'Sandwich', E),
        ('Jollibee', 'Chickenjoy', N), ('Chocolate', "Valentine's", N), ('Honey', 'Sticky', H), ('Fried Chicken', 'Drumstick', N),
        ('Milk Tea', 'Pearls', N), ('Donut', 'Hole', N), ('Hotdog', 'Bun', E), ('Fries', 'Potato', E),
        ('Ketchup', 'Bottle', H), ('Mango', 'Guimaras', E), ('Watermelon', 'Seeds', E), ('Steak', 'Grill', N),
        ('Shawarma', 'Wrap', N), ('Ramen', 'Broth', H), ('Cookies', 'Jar', N), ('Soup', 'Warm', H),
    ],
    "animals": [
        ('Lion', 'Mane', E), ('Cat', 'Whiskers', E), ('Dolphin', 'Flipper', N), ('Eagle', 'Sky', H),
        ('Frog', 'Pond', H), ('Horse', 'Saddle', N), ('Butterfly', 'Cocoon', N), ('Crocodile', 'Swamp', H),
        ('Chicken', 'Egg', E), ('Rabbit', 'Carrot', N), ('Monkey', 'Banana', E), ('Penguin', 'Tuxedo', N),
        ('Owl', 'Midnight', N), ('Snake', 'Hiss', N), ('Bee', 'Flower', H), ('Carabao', 'Rice Field', N),
        ('Octopus', 'Ink', N), ('Spider', 'Web', N), ('Turtle', 'Slow', H), ('Parrot', 'Repeat', N),
        ('Goat', 'Horns', E), ('Mosquito', 'Itch', E),
    ],
    "places": [
        ('Beach', 'Sand', N), ('Hospital', 'Stretcher', N), ('Library', 'Quiet', N), ('Airport', 'Passport', E),
        ('Mall', 'Sale', E), ('Church', 'Sunday', H), ('Park', 'Bench', N), ('Hotel', 'Key', H),
        ('Cinema', 'Ticket', N), ('Mountain', 'Summit', N), ('Restaurant', 'Menu', N), ('Gym', 'Sweat', N),
        ('Office', 'Monday', H), ('Zoo', 'Cage', E), ('Bank', 'Vault', N), ('Palengke', 'Haggle', N),
        ('Bakery', 'Oven', N), ('Prison', 'Bars', N), ('Resort', 'Pool', N), ('Museum', 'Old', H),
        ('Cemetery', 'Undas', N), ('Barbershop', 'Razor', E),
    ],
    "technology": [
        ('Laptop', 'Battery', E), ('Phone', 'Call', E), ('Facebook', 'Like', N), ('Headphones', 'Ears', N),
        ('Keyboard', 'Letters', H), ('Wi-Fi', 'Router', N), ('Email', 'Inbox', N), ('Camera', 'Flash', N),
        ('Robot', 'Metal', H), ('Printer', 'Paper', N), ('TikTok', 'Dance', N), ('Messenger', 'Chat', N),
        ('Smartwatch', 'Steps', H), ('Charger', 'Plug', E), ('Mouse', 'Click', N), ('Google', 'Search', N),
        ('Selfie Stick', 'Tourist', N), ('USB', 'Port', N), ('Game Console', 'Controller', N), ('GCash', 'Load', N),
        ('Smart TV', 'Remote', N), ('Password', 'Lock', E),
    ],
    "sports": [
        ('Football', 'Goal', E), ('Tennis', 'Racket', N), ('Boxing', 'Gloves', N), ('Swimming', 'Chlorine', H),
        ('Volleyball', 'Net', H), ('Chess', 'Knight', N), ('Running', 'Sneakers', E), ('Golf', 'Caddie', N),
        ('Skateboarding', 'Ramp', H), ('Baseball', 'Pitcher', H), ('Bowling', 'Pins', N), ('Arnis', 'Sticks', H),
        ('Karate', 'Belt', N), ('Marathon', 'Distance', H), ('Yoga', 'Mat', H), ('Cycling', 'Pedal', N),
        ('Table Tennis', 'Paddle', N), ('Weightlifting', 'Heavy', H), ('Mobile Legends', 'Rank', N), ('Referee', 'Whistle', N),
        ('Medal', 'Podium', E), ('Sabong', 'Pit', H),
    ],
    "entertainment": [
        ('Movie', 'Screen', E), ('Superman', 'Cape', E), ('Concert', 'Stage', N), ('Karaoke', 'Score', H),
        ('Cartoon', 'Saturday Morning', N), ('Magician', 'Wand', N), ('Netflix', 'Binge', N), ('Horror', 'Dark', H),
        ('Guitar', 'Strings', N), ('Singer', 'Voice', N), ('Darna', 'Stone', N), ('Teleserye', 'Primetime', N),
        ('Podcast', 'Episode', N), ('Spider-Man', 'Swing', N), ('Disney', 'Castle', H), ('Popcorn', 'Butter', E),
        ('Comedian', 'Punchline', N), ('Talent Show', 'Judges', N), ('Vlogger', 'Subscribe', N), ('Zombie', 'Brains', E),
        ('K-Pop', 'Idol', N), ('Eat Bulaga', 'Noontime', N),
    ],
    "household": [
        ('Spoon', 'Stir', E), ('Pillow', 'Feathers', E), ('Chair', 'Legs', N), ('Broom', 'Sweep', N),
        ('Refrigerator', 'Cold', H), ('Toothbrush', 'Bristles', N), ('Electric Fan', 'Breeze', N), ('Mirror', 'Reflection', N),
        ('Candle', 'Wax', N), ('Bucket', 'Water', H), ('Plate', 'Dinner', E), ('Rice Cooker', 'Steam', N),
        ('Towel', 'Dry', N), ('Curtain', 'Window', H), ('Kettle', 'Boil', N), ('Tabo', 'Banyo', N),
        ('Remote Control', 'Channel', N), ('Bed', 'Mattress', N), ('Lamp', 'Bulb', N), ('Washing Machine', 'Laundry', N),
        ('Scissors', 'Cut', E), ('Walis Tingting', 'Coconut', H),
    ],
    "professions": [
        ('Doctor', 'Stethoscope', E), ('Teacher', 'Chalk', N), ('Chef', 'Apron', N), ('Police', 'Badge', N),
        ('Pilot', 'Cockpit', N), ('Lawyer', 'Case', H), ('Engineer', 'Bridge', H), ('Farmer', 'Harvest', N),
        ('Dentist', 'Cavity', N), ('Actor', 'Script', N), ('Firefighter', 'Hose', N), ('Programmer', 'Code', N),
        ('Jeepney Driver', 'Barya', N), ('Call Center Agent', 'Night Shift', H), ('Photographer', 'Lens', N), ('Mayor', 'Election', H),
        ('Waiter', 'Tip', N), ('Carpenter', 'Wood', H), ('Veterinarian', 'Paws', N), ('Tindera', 'Sukli', N),
        ('Scientist', 'Lab Coat', N), ('Delivery Rider', 'Parcel', N),
    ],
    "transportation": [
        ('Car', 'Garage', E), ('Bus', 'Terminal', E), ('Airplane', 'Wings', N), ('Bicycle', 'Bell', E),
        ('Boat', 'Harbor', N), ('Jeepney', 'Para Po', N), ('Subway', 'Underground', H), ('Rocket', 'Countdown', H),
        ('Truck', 'Cargo', N), ('Scooter', 'Kick', N), ('Grab', 'App', N), ('Pedicab', 'Barangay', H),
        ('Ambulance', 'Siren', E), ('Cruise Ship', 'Deck', N), ('Bangka', 'Outrigger', N), ('Hot Air Balloon', 'Basket', H),
        ('Elevator', 'Floors', E), ('Jet Ski', 'Splash', N), ('Bullet Train', 'Japan', N), ('Tank', 'Army', H),
        ('Cable Car', 'Mountain View', N), ('Wheelchair', 'Wheels', N),
    ],
    "school": [
        ('Pencil', 'Sharpener', E), ('Notebook', 'Pages', E), ('Math', 'Numbers', N), ('Exam', 'Pressure', N),
        ('Principal', 'Assembly', H), ('Backpack', 'Straps', N), ('Recess', 'Snack', N), ('Graduation', 'Toga', N),
        ('Blackboard', 'Dust', N), ('Homework', 'Deadline', N), ('Crayons', 'Coloring', E), ('Ruler', 'Inches', N),
        ('Field Trip', 'Permission Slip', N), ('Report Card', 'Grades', N), ('Uniform', 'Ironing', N), ('Classroom', 'Desks', N),
        ('History', 'Heroes', N), ('Scholarship', 'Free', H), ('Thesis', 'Defense', H), ('Recitation', 'Called', H),
        ('Cheating', 'Kodigo', N), ('Eraser', 'Mistake', E),
    ],
    "nature": [
        ('Sun', 'Daylight', E), ('Rain', 'Puddle', E), ('River', 'Current', N), ('Forest', 'Trees', N),
        ('Rose', 'Thorns', N), ('Typhoon', 'Signal', H), ('Rainbow', 'Colors', N), ('Earthquake', 'Drill', H),
        ('Star', 'Twinkle', N), ('Desert', 'Thirst', H), ('Ocean', 'Salt', H), ('Cloud', 'Fluffy', N),
        ('Thunder', 'Rumble', E), ('Coconut Tree', 'Buko', H), ('Waterfall', 'Mist', N), ('Cave', 'Echo', N),
        ('Sunflower', 'Yellow', N), ('Coral Reef', 'Snorkel', N), ('Bamboo', 'Panda', H), ('Hill', 'Bohol', N),
        ('Mango Tree', 'Shade', H), ('Wind', 'Kite', E),
    ],
    "filipino": [
        ('Adobo', 'Vinegar', N), ('Kalesa', 'Intramuros', N), ('Halo-Halo', 'Shaved Ice', N), ('Balut', 'Duck', H),
        ('Sari-Sari Store', 'Tingi', N), ('Tinikling', 'Poles', H), ('Fiesta', 'Banderitas', N), ('Lechon', 'Spit', H),
        ('Bayanihan', 'Neighbors', H), ('Barong', 'Piña', N), ('Pandesal', 'Breakfast', N), ('Taho', 'Morning Vendor', N),
        ('Kare-Kare', 'Bagoong', N), ('Sinulog', 'Cebu', H), ('Simbang Gabi', 'Bibingka', H), ('Pancit', 'Long Life', N),
        ('Bahay Kubo', 'Nipa', N), ('Sipa', 'Washer', N), ('Tumbang Preso', 'Can', N), ('Mano Po', 'Forehead', N),
        ('Kuya', 'Eldest', E), ('Lola', 'Rocking Chair', E), ('Pasalubong', 'Balikbayan', N), ('Kwek-Kwek', 'Orange', N),
    ],
    "memes": [
        ('Marites', 'Kapitbahay', N), ('Charot', 'Kidding', N), ('Sana All', 'Inggit', N), ('Lodi', 'Fan', N),
        ('Petmalu', 'Backwards', H), ('Bes', 'Kwentuhan', N), ('Gigil', 'Cute Baby', N), ('Ghosting', 'Unreplied', N),
        ('Tito of Manila', 'Polo Shirt', E), ('Rizz', 'Flirt', N), ('6-7', 'Shrug', N), ('What Haffen Vela', 'Pronunciation', N),
        ("Okay Na 'To", 'Cooking', H), ('Bigla Kang Sumakses', 'Flex', N), ('Organic Encounter', 'Manifest', H), ('Walang Kanin', 'Mang Inasal', N),
        ('OA', 'Drama', N), ('Multo', 'Playlist', N), ('Crashing Out', 'Meltdown', N), ('Delulu', 'Fantasy', N),
        ('Pak Ganern', 'Runway', N), ('Jejemon', 'Text Speak', N), ('Mema', 'Comment Section', N), ('Hugot', 'Heartbreak', N),
        ('Sabaw', 'Puyat', N), ('Kanal Humor', 'Group Chat', H), ('Petsa de Peligro', 'Wallet', N), ('Ninong', 'Christmas', E),
        ('Shookt', 'Jaw Drop', H), ('Clock It', 'Caught', N), ('Beshie', 'Matching Outfits', H), ('Accla', 'Sassy', H),
        ('Lowkey', 'Under the Radar', N), ('Tropa', 'Gala', H), ('Ayuda', 'Pila', N), ('Kape Muna', 'Pause', N),
    ],
    "mixed": [
        ('Birthday', 'Cake', N), ('Ghost', 'Haunted', N), ('King', 'Throne', E), ('Gold', 'Karat', E),
        ('Map', 'Directions', N), ('Ring', 'Finger', N), ('Dream', 'Sleep', N), ('Pirate', 'Eye Patch', N),
        ('Umbrella', 'Drizzle', N), ('Wedding', 'Bouquet', H), ('Angel', 'Halo', N), ('Superhero', 'Rescue', E),
        ('Diamond', 'Sparkle', N), ('Crown', 'Pageant', N), ('Treasure', 'Buried', H), ('Mask', 'Halloween', N),
        ('Alien', 'UFO', N), ('Mermaid', 'Tail', N), ('Secret', 'Whisper', H), ('Gift', 'Ribbon', N),
        ('Wish', 'Genie', H), ('Bomb', 'Fuse', N),
    ],
}


def main() -> None:
    known = {cid for cid, _ in CATEGORIES}
    assert set(WORDS) <= known, set(WORDS) - known
    pairs = []
    for cid, _ in CATEGORIES:
        for i, (main_word, clue_word, difficulty) in enumerate(WORDS.get(cid, []), start=1):
            assert main_word.lower() not in clue_word.lower() and clue_word.lower() not in main_word.lower(), main_word
            pairs.append({
                "id": f"{cid}-{i:03d}",
                "mainWord": main_word,
                "clueWord": clue_word,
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
