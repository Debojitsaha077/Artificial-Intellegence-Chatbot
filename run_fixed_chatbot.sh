#!/bin/bash

echo "============================================================"
echo "  AI CHATBOT - FIXED VERSION WITH VISIBLE INPUT BOX"
echo "============================================================"
echo ""

echo "Cleaning old compiled files..."
rm -f *.class

echo ""
echo "Compiling the FIXED version..."
javac ChatbotApplicationV2.java ChatbotEngine.java MachineLearningEngine.java KnowledgeBase.java ConversationContext.java

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Compilation failed!"
    exit 1
fi

echo ""
echo "[SUCCESS] Compilation completed!"
echo ""
echo "Launching FIXED chatbot with visible input box..."
echo ""
echo "============================================================"
echo "  IMPORTANT: Look for the text box at the BOTTOM!"
echo "  It will say 'Type your message here and press Enter...'"
echo "============================================================"
echo ""

java ChatbotApplicationV2

echo ""
echo "Chatbot closed."
