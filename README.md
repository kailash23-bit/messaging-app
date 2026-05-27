# Messaging App - Clean Copy

This is a clean copy of the messaging application without any sensitive data or Git history.

## Setup Instructions

1. **Configure Server Connection**
   - Copy config.properties.template to config.properties
   - Edit config.properties and set your server IP and port

2. **Compile the Application**
   `
   .\compile_client.bat
   `

3. **Run the Application**
   `
   .\run_client.bat
   `

## Project Structure

- src/ - Source code files
- in/ - Compiled .class files (generated after compilation)
- .vscode/ - VS Code configuration
- compile_client.bat - Compilation script
- un_client.bat - Run script
- config.properties.template - Server configuration template

## Important Notes

- .class files are always generated in the in/ directory
- Never commit config.properties with actual server details
- The in/ directory is excluded from version control

## Dependencies

- Java JDK 8 or higher
- MySQL Connector JAR (if using database features)

