HotelHub
HotelHub is a Java console-based hotel management system developed for the Advanced Software Engineering course. The project rebuilds a legacy hotel system using object-oriented programming, SOLID principles, and design patterns to make the system easier to maintain and extend.
Features
- Receptionist: Register guests, view rooms, create and manage bookings, process payments, check guests in and out, cancel bookings, mark no-shows, and undo or redo supported actions.
- Housekeeping: View open cleaning tasks and mark rooms as cleaned.
- Manager: Change pricing policies and payment providers, view and export monthly occupancy and revenue reports, and set the application date for testing.
- Pricing and payments: Standard pricing and Ramadan Offer, membership discounts, optional extras, refund rules, and two payment SDK adapters.
- Notifications: Console-based email and SMS notifications, housekeeping tasks, and booking-event audit records.
Requirements
- JDK 17 or newer (Java 25 was used during development).
- IntelliJ IDEA, Eclipse, or a terminal with java and javac available.
- Git (to clone the repository).
No Maven, Gradle, database, or external Java libraries are required.
Build and Run
Clone the repository:
git clone https://github.com/s12428120-create/HotelHub1.git
cd HotelHub1
Alternatively, download the ZIP from GitHub and extract it.
Using IntelliJ IDEA
1. Open the project root folder in IntelliJ IDEA.
2. Select JDK 17 or newer in Project Structure.
3. If necessary, mark src as a Sources Root.
4. Open src/hotelhub/app/Main.java and run its main method.
5. Make sure the run configuration's working directory is the project root (the folder containing rooms.txt and hotelhub.properties).
Using Windows PowerShell
Run the following commands from the project root:
New-Item -ItemType Directory -Force out | Out-Null
$sources = @(Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d out @sources
java -cp out hotelhub.app.Main
Using Linux or macOS
mkdir -p out
find src -name '*.java' > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -cp out hotelhub.app.Main
Main Menu
Loaded rooms: 8

========== HOTEL HUB ==========
1. Receptionist
2. Housekeeping
3. Manager
4. Run Acceptance Scenarios
0. Exit
Select an option by entering its number. Enter dates in YYYY-MM-DD format and report months in YYYY-MM format.
Project Structure
HotelHub1/
├── src/
│   ├── com/thirdparty/         # Original payment SDK classes
│   └── hotelhub/
│       ├── app/                # Main, configuration and dependency wiring
│       ├── command/            # Commands and undo/redo history
│       ├── event/              # Booking events and observer interfaces
│       ├── exception/          # Domain exceptions
│       ├── infrastructure/     # Room loader, clock and report writer
│       ├── model/              # Rooms, guests, bookings and value objects
│       ├── notification/       # Notifications, housekeeping and audit observers
│       ├── payment/            # Payment adapters and gateway registry
│       ├── pricing/            # Pricing, extras and refund policies
│       ├── repository/         # Repository interfaces and in-memory storage
│       ├── service/            # Application services
│       └── ui/                 # Console menus and acceptance scenarios
├── hotelhub.properties         # Application configuration
├── rooms.txt                   # Initial room data
└── README.md
Design Patterns
Pattern	Usage in HotelHub
Factory Method	Create different room types through room factories.
Builder	Construct and validate bookings.
Strategy	Switch pricing policies and separate refund calculation rules.
Decorator	Combine optional services with the base room price.
Adapter	Integrate PayFast and GlobalPay without modifying their SDKs.
State	Manage booking lifecycle transitions and allowed actions.
Observer	Notify email, SMS, housekeeping, and audit observers of booking events.
Command	Encapsulate receptionist actions and support undo and redo.


Configuration
The hotelhub.properties file contains the default payment provider, VAT multiplier, demo payment credentials, room file path, and report file setting. The default payment provider is PAYFAST and the VAT multiplier is 1.16.

Room data is loaded from rooms.txt using the format TYPE;ROOM_NUMBER[;STATUS]. If the status is omitted, it defaults to AVAILABLE. The supplied file contains eight rooms, including one under maintenance.

The payment SDKs and notification senders are used for demonstration purposes. Bookings, guests, and other operational data are stored in memory and reset when the application closes. The manager can export monthly reports to a text file by entering an output path.
Acceptance Testing
Select 4. Run Acceptance Scenarios from the main menu. The runner executes the 24 scenarios from Appendix A of the project specification and prints the expected result, actual result, and PASS or FAIL for each scenario.
Category	Scenarios
Pricing	5
Payments	3
Refunds	5
Lifecycle and validation	8
Undo and redo	3
Total	24


The submitted ZIP snapshot was compiled with Java 17 compatibility and tested using OpenJDK 21. The acceptance runner reported:
Passed: 24
Failed: 0
Total: 24
Team Members
- Ahmad Dweikat
- Mohammad Alawneh
- Qusai Al-Amouri
This project was developed as a team for the Advanced Software Engineering course. The detailed design, pattern justifications, and individual contributions are described in the separate design document
