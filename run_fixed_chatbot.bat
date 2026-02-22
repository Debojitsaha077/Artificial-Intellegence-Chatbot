@echo off
echo ============================================================
echo   AI CHATBOT - FIXED VERSION WITH VISIBLE INPUT BOX
echo ============================================================
echo.

echo Cleaning old compiled files...
del /Q *.class 2>nul

echo.
echo Compiling the FIXED version...
javac ChatbotApplicationV2.java ChatbotEngine.java MachineLearningEngine.java KnowledgeBase.java ConversationContext.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo.
echo [SUCCESS] Compilation completed!
echo.
echo Launching FIXED chatbot with visible input box...
echo.
echo ============================================================
echo   IMPORTANT: Look for the text box at the BOTTOM!
echo   It will say "Type your message here and press Enter..."
echo ============================================================
echo.

java ChatbotApplicationV2

echo.
echo Chatbot closed.
pause
