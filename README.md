# Personal Library Manager

**Author:** [Adrielle Franz P. Mabia]  
**Course / Year:** [BSIT - 2]

## Overview
Personal Library Manager is a Java Swing desktop application for organizing and managing a personal collection of books and magazines. 

## Features
- **Add, Edit & Delete:** Add new books or magazines, select an existing row to edit its fields, or remove items from the collection.
- **Borrow & Return Workflow:** Track availability and borrower names for books using the `Borrowable` interface, while keeping magazines as reference-only items.
- **Live Search & Filter:** Search items by keyword across titles, creators, genres, or IDs, and reset the view with a single clear button.
- **Input Validation:** Prevents empty required fields and invalid numeric entries using clear dialog alerts.

## How to Run in IntelliJ IDEA
1. Download this repository and open the `LibraryManager` folder in **IntelliJ IDEA**.
2. Ensure Project SDK is set to **Java 17** under **File > Project Structure > Project**.
3. Open `src/com/library/Main.java`.
4. Click the green **Run** to launch the GUI window.

## Screenshots & Architecture

### Application Screenshot
![Personal Library Manager Screenshot](docs/screenshot.png)

### UML Class Diagram
![UML Class Diagram](docs/uml.png)

## Reflection
Working on the Personal Library Manager helped me see how putting everything into separate classes makes a GUI app less messy to work on. The hardest part for me was keeping the buttons, form inputs, and table in sync—especially switching between adding and editing items, checking that numbers like the year were valid, and updating the table after searching or borrowing/returning without getting confused about which row was picked.

I also learned that keeping the list and search code inside the Library class instead of cramming it all into MainFrame made things much easier to read and fix when something went wrong.

Here is how I used OOP in my project:
- **Abstraction:** LibraryItem is an abstract class with basic info like id, title, and year, and requires each item to have its own getDetails() method.
- **Inheritance:** Book and Magazine extend LibraryItem so they share the basic fields, while adding their own fields like author and genre for books, or issueNumber for magazines.
- **Encapsulation:** I kept fields like items, borrowed, and borrowerName private and used getters, setters, and methods to change them safely.
- **Polymorphism:** Storing everything in a List<LibraryItem> let me call getDetails() and get different results depending on whether the item was a Book or a Magazine.
- **Interfaces:** Borrowable sets the borrow, return, and check-borrowed methods for Book, so only books can be borrowed while magazines stay non-borrowable.