# Data Folder README

## Purpose of the `data` folder

This folder is used to store **binary data files** (`*.dat`) for the application.  
These files contain serialized Java objects.

---

## Git Considerations

The `*.dat` files will be **ignored in Git** (as defined in `.gitignore`) because:

1. They are **binary files** that change frequently.  
2. They can become **large** and slow down the repository.  
3. They are **generated automatically** by the application, so there is no need to version them.

---

## Why this README is needed

Since the folder may appear **empty in Git** due to ignored `.dat` files, this `README.md` ensures:

- The application runs properly, as the **data folder is neccessary** and won't be generated automatically by the application.
- The folder itself is **tracked by Git**, so it exists in all clones of the repository.  
- Developers understand the **purpose of the folder**.  
- Future maintainers know **not to remove the folder**, even though the `.dat` files are ignored.  

---

## Usage

When the application runs for the first time, it will **create the `.dat` files** automatically.  
You can safely ignore these files in Git.
