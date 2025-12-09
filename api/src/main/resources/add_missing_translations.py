#!/usr/bin/env python3
"""
Script to add missing translation keys to language files.

This script reads the base messages.properties file and adds any missing keys
to the specified language files. The English values are used as placeholders
until proper translations can be provided via Transifex or native speakers.
"""

import os
from typing import Dict, Set


def parse_properties_file(filepath: str) -> Dict[str, str]:
    """
    Parse a Java properties file and return a dictionary of key-value pairs.
    """
    properties = {}
    
    if not os.path.exists(filepath):
        print(f"Warning: File not found: {filepath}")
        return properties
    
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Remove BOM if present
    if content.startswith('\ufeff'):
        content = content[1:]
    
    current_key = None
    current_value = []
    
    for line in content.split('\n'):
        # Skip empty lines and comments
        stripped = line.strip()
        if not stripped or stripped.startswith('#'):
            continue
        
        # Check if this is a continuation line
        if current_key and (line.startswith(' ') or line.startswith('\t')):
            current_value.append(stripped)
            continue
        
        # Save previous key-value pair
        if current_key:
            properties[current_key] = ''.join(current_value)
        
        # Parse new key-value pair
        if '=' in line:
            key, _, value = line.partition('=')
            key = key.strip()
            value = value.strip()
            
            # Handle line continuation with backslash
            if value.endswith('\\'):
                current_key = key
                current_value = [value[:-1]]
            else:
                properties[key] = value
                current_key = None
                current_value = []
        else:
            current_key = None
            current_value = []
    
    # Don't forget the last key-value pair
    if current_key:
        properties[current_key] = ''.join(current_value)
    
    return properties


def get_existing_keys(filepath: str) -> Set[str]:
    """Get all keys from a properties file."""
    return set(parse_properties_file(filepath).keys())


def add_missing_keys_to_file(
    base_properties: Dict[str, str],
    lang_file: str,
    lang_code: str
) -> int:
    """
    Add missing keys to a language file.
    Returns the number of keys added.
    """
    existing_keys = get_existing_keys(lang_file)
    base_keys = set(base_properties.keys())
    missing_keys = base_keys - existing_keys
    
    if not missing_keys:
        print(f"No missing keys for {lang_code}")
        return 0
    
    # Sort missing keys for consistent ordering
    sorted_missing = sorted(missing_keys)
    
    # Read existing file content
    with open(lang_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Prepare the new content to append
    new_content = []
    new_content.append("")
    new_content.append("")
    new_content.append(f"# ============================================================================")
    new_content.append(f"# MISSING TRANSLATIONS - Added automatically")
    new_content.append(f"# These keys need to be translated from English to {lang_code.upper()}")
    new_content.append(f"# Please submit translations via https://openmrs.org/get-involved/translate-openmrs/")
    new_content.append(f"# ============================================================================")
    new_content.append("")
    
    # Group keys by prefix for better organization
    current_prefix = None
    for key in sorted_missing:
        # Get the prefix (first part before the dot)
        prefix = key.split('.')[0] if '.' in key else key
        
        # Add a section header when prefix changes
        if prefix != current_prefix:
            if current_prefix is not None:
                new_content.append("")
            new_content.append(f"# --- {prefix} ---")
            current_prefix = prefix
        
        # Add the key with English value as placeholder
        value = base_properties[key]
        new_content.append(f"{key}={value}")
    
    # Append to file
    with open(lang_file, 'a', encoding='utf-8') as f:
        f.write('\n'.join(new_content))
    
    print(f"Added {len(missing_keys)} missing keys to {lang_file}")
    return len(missing_keys)


def main():
    """Main function to add missing translations."""
    
    # Define paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    base_file = os.path.join(script_dir, 'messages.properties')
    
    language_files = {
        'si': os.path.join(script_dir, 'messages_si.properties'),
        'fr': os.path.join(script_dir, 'messages_fr.properties'),
        'pl': os.path.join(script_dir, 'messages_pl.properties'),
    }
    
    print("=" * 80)
    print("Adding Missing Translation Keys")
    print("=" * 80)
    print()
    
    # Parse base file
    print(f"Parsing base file: {base_file}")
    base_properties = parse_properties_file(base_file)
    print(f"Found {len(base_properties)} keys in base file\n")
    
    total_added = 0
    
    for lang_code, lang_file in language_files.items():
        print(f"\nProcessing {lang_code}...")
        added = add_missing_keys_to_file(base_properties, lang_file, lang_code)
        total_added += added
    
    print("\n" + "=" * 80)
    print(f"Total keys added: {total_added}")
    print("=" * 80)
    print("\nNote: The added keys contain English values as placeholders.")
    print("Please submit proper translations via https://openmrs.org/get-involved/translate-openmrs/")


if __name__ == '__main__':
    main()
