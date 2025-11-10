#!/bin/bash

# Script to publish HANA SQL Parser to GitHub
# Usage: ./publish.sh <github-username> <repo-name>
# Example: ./publish.sh myusername hana-sql-parser

if [ $# -lt 2 ]; then
    echo "Usage: $0 <github-username> <repo-name>"
    echo "Example: $0 myusername hana-sql-parser"
    exit 1
fi

GITHUB_USER=$1
REPO_NAME=$2
REPO_URL="https://github.com/${GITHUB_USER}/${REPO_NAME}.git"

echo "═══════════════════════════════════════════════════════"
echo "   Publishing HANA SQL Parser to GitHub"
echo "═══════════════════════════════════════════════════════"
echo ""
echo "Repository: ${REPO_URL}"
echo ""

# Check if remote already exists
if git remote get-url origin > /dev/null 2>&1; then
    echo "⚠️  Remote 'origin' already exists:"
    git remote -v
    echo ""
    read -p "Do you want to update it? (y/n) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "Aborted."
        exit 1
    fi
    git remote set-url origin "${REPO_URL}"
else
    git remote add origin "${REPO_URL}"
fi

# Ensure we're on main branch
git branch -M main

echo "✅ Remote configured: ${REPO_URL}"
echo ""
echo "📝 Current commit:"
git log --oneline -1
echo ""
echo "📦 Files to push:"
git ls-files | wc -l | xargs echo "   Total files:"
echo ""
read -p "Ready to push to GitHub? (y/n) " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Aborted."
    exit 1
fi

echo ""
echo "🚀 Pushing to GitHub..."
git push -u origin main

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Successfully published to GitHub!"
    echo "   Repository: ${REPO_URL}"
else
    echo ""
    echo "❌ Push failed. Please check:"
    echo "   1. Repository exists on GitHub"
    echo "   2. You have push access"
    echo "   3. GitHub credentials are configured"
    exit 1
fi

