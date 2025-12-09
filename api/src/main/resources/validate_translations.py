#!/usr/bin/env python3
"""
Validation Script for OpenMRS Translation Files

This script validates that all translation files contain all keys from the
base messages.properties file and checks for proper UTF-8 encoding.
"""

import os
import sys
from typing import Dict, Set, List, Tuple


def parse_properties_file(filepath: str) -> Dict[str, str]:
    """
    Parse a Java properties file and return a dictionary of key-value pairs.
    """
    properties = {}
    
    if not os.path.exists(filepath):
        print(f"ERROR: File not found: {filepath}")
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


def check_utf8_encoding(filepath: str) -> Tuple[bool, str]:
    """
    Check if a file is properly encoded in UTF-8.
    Returns (is_valid, error_message).
    """
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            f.read()
        return True, ""
    except UnicodeDecodeError as e:
        return False, str(e)


def validate_language_file(
    base_properties: Dict[str, str],
    lang_file: str,
    lang_code: str
) -> Tuple[bool, List[str]]:
    """
    Validate a language file against the base properties.
    Returns (is_valid, list_of_issues).
    """
    issues = []
    
    # Check file exists
    if not os.path.exists(lang_file):
        issues.append(f"File not found: {lang_file}")
        return False, issues
    
    # Check UTF-8 encoding
    is_utf8, utf8_error = check_utf8_encoding(lang_file)
    if not is_utf8:
        issues.append(f"UTF-8 encoding error: {utf8_error}")
    
    # Parse language file
    lang_properties = parse_properties_file(lang_file)
    
    # Check for missing keys
    base_keys = set(base_properties.keys())
    lang_keys = set(lang_properties.keys())
    missing_keys = base_keys - lang_keys
    
    if missing_keys:
        issues.append(f"Missing {len(missing_keys)} keys")
        # List first 10 missing keys as examples
        for key in sorted(missing_keys)[:10]:
            issues.append(f"  - {key}")
        if len(missing_keys) > 10:
            issues.append(f"  ... and {len(missing_keys) - 10} more")
    
    # Check for extra keys (keys in language file but not in base)
    extra_keys = lang_keys - base_keys
    if extra_keys:
        # This is just a warning, not an error
        issues.append(f"INFO: {len(extra_keys)} extra keys (language-specific)")
    
    # Calculate coverage
    coverage = (len(lang_keys & base_keys) / len(base_keys) * 100) if base_keys else 0
    
    is_valid = len(missing_keys) == 0 and is_utf8
    
    return is_valid, issues, coverage, len(missing_keys)


def main():
    """Main function to validate translation files."""
    
    # Define paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    base_file = os.path.join(script_dir, 'messages.properties')
    
    language_files = {
        'si': os.path.join(script_dir, 'messages_si.properties'),
        'fr': os.path.join(script_dir, 'messages_fr.properties'),
        'pl': os.path.join(script_dir, 'messages_pl.properties'),
    }
    
    print("=" * 80)
    print("OpenMRS Translation File Validation")
    print("=" * 80)
    print()
    
    # Parse base file
    print(f"Base file: {base_file}")
    base_properties = parse_properties_file(base_file)
    print(f"Base file keys: {len(base_properties)}")
    print()
    
    # Validate each language file
    all_valid = True
    results = []
    
    print("-" * 80)
    print(f"{'Language':<10} {'Status':<10} {'Coverage':<12} {'Missing':<10} {'Issues'}")
    print("-" * 80)
    
    for lang_code, lang_file in language_files.items():
        is_valid, issues, coverage, missing_count = validate_language_file(
            base_properties, lang_file, lang_code
        )
        
        status = "PASS" if is_valid else "FAIL"
        status_symbol = "[OK]" if is_valid else "[X]"
        
        print(f"{lang_code:<10} {status_symbol:<10} {coverage:.1f}%{'':<7} {missing_count:<10} {len(issues)}")
        
        results.append({
            'lang_code': lang_code,
            'is_valid': is_valid,
            'coverage': coverage,
            'missing': missing_count,
            'issues': issues
        })
        
        if not is_valid:
            all_valid = False
    
    print("-" * 80)
    print()
    
    # Print detailed issues for failed validations
    for result in results:
        if result['issues']:
            print(f"\nDetails for {result['lang_code'].upper()}:")
            for issue in result['issues']:
                print(f"  {issue}")
    
    print()
    print("=" * 80)
    
    if all_valid:
        print("VALIDATION PASSED: All translation files are complete!")
        print("=" * 80)
        return 0
    else:
        print("VALIDATION FAILED: Some translation files have issues.")
        print("=" * 80)
        return 1


if __name__ == '__main__':
    sys.exit(main())
