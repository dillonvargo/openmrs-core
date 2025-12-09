#!/usr/bin/env python3
"""
Gap Analysis Script for OpenMRS Translation Files

This script compares language translation files against the base English
messages.properties file to identify missing translation keys.
"""

import os
import re
from collections import defaultdict
from typing import Dict, Set, List, Tuple

# Priority categories based on key prefixes
HIGH_PRIORITY_PREFIXES = [
    'error.',
    'general.',
    'auth.',
    'login.',
    'header.',
    'Navigation.',
    'Patient.',
    'Person.',
    'Encounter.',
    'fix.',
    'require.',
]

MEDIUM_PRIORITY_PREFIXES = [
    'admin.',
    'options.',
    'User.',
    'Role.',
    'Privilege.',
    'Location.',
    'Provider.',
    'Program.',
    'Order.',
    'Concept.',
    'Form.',
    'Field.',
    'Obs.',
    'Visit.',
    'Relationship.',
    'searchWidget.',
]

# Everything else is low priority


def parse_properties_file(filepath: str) -> Dict[str, str]:
    """
    Parse a Java properties file and return a dictionary of key-value pairs.
    Handles multi-line values and comments.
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
        if current_key and line.startswith(' ') or line.startswith('\t'):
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


def get_priority(key: str) -> str:
    """Determine the priority level of a translation key."""
    for prefix in HIGH_PRIORITY_PREFIXES:
        if key.startswith(prefix):
            return 'HIGH'
    for prefix in MEDIUM_PRIORITY_PREFIXES:
        if key.startswith(prefix):
            return 'MEDIUM'
    return 'LOW'


def find_missing_keys(base_keys: Set[str], lang_keys: Set[str]) -> Set[str]:
    """Find keys that are in base but not in language file."""
    return base_keys - lang_keys


def categorize_missing_keys(missing_keys: Set[str]) -> Dict[str, List[str]]:
    """Categorize missing keys by priority."""
    categorized = {
        'HIGH': [],
        'MEDIUM': [],
        'LOW': []
    }
    
    for key in sorted(missing_keys):
        priority = get_priority(key)
        categorized[priority].append(key)
    
    return categorized


def generate_report(
    lang_code: str,
    base_properties: Dict[str, str],
    lang_properties: Dict[str, str],
    output_dir: str
) -> Tuple[int, Dict[str, int]]:
    """Generate a detailed report for a language file."""
    
    base_keys = set(base_properties.keys())
    lang_keys = set(lang_properties.keys())
    
    missing_keys = find_missing_keys(base_keys, lang_keys)
    categorized = categorize_missing_keys(missing_keys)
    
    report_path = os.path.join(output_dir, f'missing_translations_{lang_code}.txt')
    
    with open(report_path, 'w', encoding='utf-8') as f:
        f.write(f"=" * 80 + "\n")
        f.write(f"TRANSLATION GAP ANALYSIS REPORT - {lang_code.upper()}\n")
        f.write(f"=" * 80 + "\n\n")
        
        f.write(f"Base file keys: {len(base_keys)}\n")
        f.write(f"Language file keys: {len(lang_keys)}\n")
        f.write(f"Missing keys: {len(missing_keys)}\n")
        f.write(f"Coverage: {(len(lang_keys) / len(base_keys) * 100):.1f}%\n\n")
        
        f.write(f"Missing keys by priority:\n")
        f.write(f"  HIGH:   {len(categorized['HIGH'])}\n")
        f.write(f"  MEDIUM: {len(categorized['MEDIUM'])}\n")
        f.write(f"  LOW:    {len(categorized['LOW'])}\n\n")
        
        f.write("-" * 80 + "\n")
        f.write("HIGH PRIORITY MISSING KEYS\n")
        f.write("(Common UI elements, error messages, core functionality)\n")
        f.write("-" * 80 + "\n\n")
        
        for key in categorized['HIGH']:
            f.write(f"{key}={base_properties[key]}\n")
        
        f.write("\n" + "-" * 80 + "\n")
        f.write("MEDIUM PRIORITY MISSING KEYS\n")
        f.write("(Administrative interfaces, module management)\n")
        f.write("-" * 80 + "\n\n")
        
        for key in categorized['MEDIUM']:
            f.write(f"{key}={base_properties[key]}\n")
        
        f.write("\n" + "-" * 80 + "\n")
        f.write("LOW PRIORITY MISSING KEYS\n")
        f.write("(Legacy features, rarely used components)\n")
        f.write("-" * 80 + "\n\n")
        
        for key in categorized['LOW']:
            f.write(f"{key}={base_properties[key]}\n")
    
    print(f"Report generated: {report_path}")
    
    priority_counts = {
        'HIGH': len(categorized['HIGH']),
        'MEDIUM': len(categorized['MEDIUM']),
        'LOW': len(categorized['LOW'])
    }
    
    return len(missing_keys), priority_counts


def main():
    """Main function to run the gap analysis."""
    
    # Define paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    base_file = os.path.join(script_dir, 'messages.properties')
    
    language_files = {
        'si': os.path.join(script_dir, 'messages_si.properties'),
        'fr': os.path.join(script_dir, 'messages_fr.properties'),
        'pl': os.path.join(script_dir, 'messages_pl.properties'),
    }
    
    output_dir = script_dir
    
    print("=" * 80)
    print("OpenMRS Translation Gap Analysis")
    print("=" * 80)
    print()
    
    # Parse base file
    print(f"Parsing base file: {base_file}")
    base_properties = parse_properties_file(base_file)
    print(f"Found {len(base_properties)} keys in base file\n")
    
    # Summary table
    print("-" * 80)
    print(f"{'Language':<10} {'Total Keys':<12} {'Missing':<10} {'Coverage':<10} {'High':<8} {'Medium':<8} {'Low':<8}")
    print("-" * 80)
    
    results = {}
    
    for lang_code, lang_file in language_files.items():
        print(f"\nAnalyzing {lang_code}...")
        lang_properties = parse_properties_file(lang_file)
        
        missing_count, priority_counts = generate_report(
            lang_code,
            base_properties,
            lang_properties,
            output_dir
        )
        
        coverage = (len(lang_properties) / len(base_properties) * 100)
        
        results[lang_code] = {
            'total': len(lang_properties),
            'missing': missing_count,
            'coverage': coverage,
            'priorities': priority_counts
        }
        
        print(f"{lang_code:<10} {len(lang_properties):<12} {missing_count:<10} {coverage:.1f}%{'':<5} "
              f"{priority_counts['HIGH']:<8} {priority_counts['MEDIUM']:<8} {priority_counts['LOW']:<8}")
    
    print("\n" + "=" * 80)
    print("Analysis complete. Reports generated in:", output_dir)
    print("=" * 80)
    
    return results


if __name__ == '__main__':
    main()
