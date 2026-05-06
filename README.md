# Lost and Found Android App

This is a simple Lost and Found Android application developed for SIT708 Task 7.1.  
The app allows users to create lost or found item adverts, save them locally using SQLite, view all saved adverts, search/filter items, upload an image, view item details, and remove items from the database.

## Features

- Create a new lost or found advert
- Save advert details using SQLite
- View all saved lost and found items
- Search/filter items by name, category, or post type
- Upload an image for each advert
- Display item details
- Show timestamp such as "Just now" or "2 days ago"
- Remove an item from the database

## App Screens

The application has four main screens:

1. **Home Screen**
   - Allows the user to create a new advert or view all lost and found items.

2. **Create Advert Screen**
   - Allows the user to enter item details such as:
     - Lost or Found type
     - Name
     - Phone number
     - Description
     - Date
     - Location
     - Category
     - Image

3. **Item List Screen**
   - Displays all saved adverts from the SQLite database.
   - Includes search/filter functionality.

4. **Item Detail Screen**
   - Displays the full details of the selected item.
   - Shows the uploaded image and timestamp.
   - Allows the user to remove the item.

## Technologies Used

- Java
- Android Studio
- SQLite
- XML Layouts
- ListView
- Bitmap image handling

## SQLite Database

The app uses a local SQLite database to store lost and found adverts.

The database table stores:

- ID
- Post type
- Name
- Phone
- Description
- Date
- Location
- Category
- Image path
- Timestamp

Main database functions include:

- `insertItem()` - saves a new advert
- `getAllItems()` - retrieves all adverts
- `getItemById()` - retrieves one selected advert
- `searchItems()` - searches/filter adverts
- `deleteItem()` - removes an advert

## Image Upload

The app allows the user to select an image from the device or emulator.  
The selected image URI is saved in the database as a string.

Bitmap resizing is used when displaying the image so that large images do not cause memory issues or crash the emulator.
