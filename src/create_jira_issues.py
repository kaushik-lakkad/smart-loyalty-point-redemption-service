#!/usr/bin/env python3
"""
Jira Issue Creation Script
Reads the structured JSON hierarchy and creates Jira issues with proper parent-child linking.
"""

import json
import os
import sys
from typing import Dict, List, Optional

# Note: This script provides a template for Jira API integration
# To use with actual Jira instance, install: pip install jira
# from jira import JIRA

class JiraIssueCreator:
    """
    Creates Jira issues from structured JSON hierarchy.
    Maintains parent-child relationships from Feature -> Epic -> Story -> Sub-task
    """
    
    def __init__(self, jira_url: str = None, username: str = None, api_token: str = None):
        """
        Initialize Jira connection.
        
        Args:
            jira_url: Jira instance URL (e.g., 'https://your-domain.atlassian.net')
            username: Jira username/email
            api_token: Jira API token
        """
        self.jira_url = jira_url or os.getenv('JIRA_URL')
        self.username = username or os.getenv('JIRA_USERNAME')
        self.api_token = api_token or os.getenv('JIRA_API_TOKEN')
        self.jira_client = None
        self.created_issues = []
        self.issue_count = 0
        
        # Uncomment when ready to connect to actual Jira
        # if self.jira_url and self.username and self.api_token:
        #     self.jira_client = JIRA(
        #         server=self.jira_url,
        #         basic_auth=(self.username, self.api_token)
        #     )
    
    def create_feature(self, project_key: str, feature_data: Dict) -> Optional[str]:
        """
        Create a Feature/Initiative level issue.
        
        Args:
            project_key: Jira project key (e.g., 'ECOM')
            feature_data: Feature details
            
        Returns:
            Feature issue key (e.g., 'ECOM-1')
        """
        issue_dict = {
            'project': {'key': project_key},
            'summary': feature_data['summary'],
            'description': feature_data['description'],
            'issuetype': {'name': feature_data['issue_type']},
            'priority': {'name': feature_data.get('priority', 'Medium')}
        }
        
        # Simulated creation for demonstration
        feature_key = f"{project_key}-{self.issue_count + 1}"
        self.issue_count += 1
        
        self.created_issues.append({
            'key': feature_key,
            'type': 'Feature',
            'summary': feature_data['summary'],
            'parent': None
        })
        
        print(f"✓ Created Feature: {feature_key} - {feature_data['summary']}")
        
        # Actual Jira creation (uncomment when connected):
        # new_issue = self.jira_client.create_issue(fields=issue_dict)
        # return new_issue.key
        
        return feature_key
    
    def create_epic(self, project_key: str, epic_data: Dict, parent_key: str = None) -> Optional[str]:
        """
        Create an Epic level issue.
        
        Args:
            project_key: Jira project key
            epic_data: Epic details
            parent_key: Parent Feature key (if applicable)
            
        Returns:
            Epic issue key
        """
        issue_dict = {
            'project': {'key': project_key},
            'summary': epic_data['summary'],
            'description': epic_data['description'],
            'issuetype': {'name': epic_data['issue_type']},
            'priority': {'name': epic_data.get('priority', 'Medium')}
        }
        
        # Add parent link if provided
        if parent_key:
            issue_dict['parent'] = {'key': parent_key}
        
        # Simulated creation
        epic_key = f"{project_key}-{self.issue_count + 1}"
        self.issue_count += 1
        
        self.created_issues.append({
            'key': epic_key,
            'type': 'Epic',
            'summary': epic_data['summary'],
            'parent': parent_key
        })
        
        print(f"  ✓ Created Epic: {epic_key} - {epic_data['summary']}")
        
        # Actual Jira creation:
        # new_issue = self.jira_client.create_issue(fields=issue_dict)
        # return new_issue.key
        
        return epic_key
    
    def create_story(self, project_key: str, story_data: Dict, parent_epic_key: str) -> Optional[str]:
        """
        Create a Story/Task level issue.
        
        Args:
            project_key: Jira project key
            story_data: Story details
            parent_epic_key: Parent Epic key
            
        Returns:
            Story issue key
        """
        # Format acceptance criteria as a bulleted list
        acceptance_criteria = story_data.get('acceptance_criteria', [])
        ac_text = "\n".join([f"* {criterion}" for criterion in acceptance_criteria])
        
        description = f"{story_data['description']}\n\n*Acceptance Criteria:*\n{ac_text}"
        
        issue_dict = {
            'project': {'key': project_key},
            'summary': story_data['summary'],
            'description': description,
            'issuetype': {'name': story_data['issue_type']},
            'priority': {'name': story_data.get('priority', 'Medium')},
            'parent': {'key': parent_epic_key}
        }
        
        # Simulated creation
        story_key = f"{project_key}-{self.issue_count + 1}"
        self.issue_count += 1
        
        self.created_issues.append({
            'key': story_key,
            'type': 'Story',
            'summary': story_data['summary'],
            'parent': parent_epic_key
        })
        
        print(f"    ✓ Created Story: {story_key} - {story_data['summary']}")
        
        # Actual Jira creation:
        # new_issue = self.jira_client.create_issue(fields=issue_dict)
        # return new_issue.key
        
        return story_key
    
    def create_subtask(self, project_key: str, subtask_data: Dict, parent_story_key: str) -> Optional[str]:
        """
        Create a Sub-task level issue.
        
        Args:
            project_key: Jira project key
            subtask_data: Sub-task details
            parent_story_key: Parent Story key
            
        Returns:
            Sub-task issue key
        """
        issue_dict = {
            'project': {'key': project_key},
            'summary': subtask_data['summary'],
            'description': subtask_data['description'],
            'issuetype': {'name': subtask_data['issue_type']},
            'priority': {'name': subtask_data.get('priority', 'Medium')},
            'parent': {'key': parent_story_key}
        }
        
        # Simulated creation
        subtask_key = f"{project_key}-{self.issue_count + 1}"
        self.issue_count += 1
        
        self.created_issues.append({
            'key': subtask_key,
            'type': 'Sub-task',
            'summary': subtask_data['summary'],
            'parent': parent_story_key
        })
        
        print(f"      ✓ Created Sub-task: {subtask_key} - {subtask_data['summary']}")
        
        # Actual Jira creation:
        # new_issue = self.jira_client.create_issue(fields=issue_dict)
        # return new_issue.key
        
        return subtask_key
    
    def process_hierarchy(self, json_file_path: str) -> Dict:
        """
        Process the entire JSON hierarchy and create all issues.
        
        Args:
            json_file_path: Path to JSON structure file
            
        Returns:
            Summary report dictionary
        """
        print("\n" + "="*70)
        print("JIRA ISSUE CREATION - LOYALTY REWARDS MODULE")
        print("="*70 + "\n")
        
        with open(json_file_path, 'r') as f:
            data = json.load(f)
        
        project_key = data['project_key']
        feature_data = data['feature']
        
        # Create Feature
        feature_key = self.create_feature(project_key, feature_data)
        
        # Process each Epic
        for epic_data in feature_data.get('epics', []):
            epic_key = self.create_epic(project_key, epic_data, feature_key)
            
            # Process each Story in the Epic
            for story_data in epic_data.get('stories', []):
                story_key = self.create_story(project_key, story_data, epic_key)
                
                # Process each Sub-task in the Story
                for subtask_data in story_data.get('subtasks', []):
                    self.create_subtask(project_key, subtask_data, story_key)
        
        # Generate summary report
        summary = self.generate_summary(project_key)
        return summary
    
    def generate_summary(self, project_key: str) -> Dict:
        """
        Generate a summary report of created issues.
        
        Args:
            project_key: Jira project key
            
        Returns:
            Summary dictionary
        """
        issue_counts = {
            'Feature': 0,
            'Epic': 0,
            'Story': 0,
            'Sub-task': 0
        }
        
        for issue in self.created_issues:
            issue_type = issue['type']
            if issue_type in issue_counts:
                issue_counts[issue_type] += 1
        
        summary = {
            'project_key': project_key,
            'total_issues': len(self.created_issues),
            'issue_breakdown': issue_counts,
            'created_issues': self.created_issues
        }
        
        print("\n" + "="*70)
        print("SUMMARY REPORT")
        print("="*70)
        print(f"Project Key: {project_key}")
        print(f"Total Issues Created: {len(self.created_issues)}")
        print(f"\nBreakdown:")
        print(f"  - Features: {issue_counts['Feature']}")
        print(f"  - Epics: {issue_counts['Epic']}")
        print(f"  - Stories: {issue_counts['Story']}")
        print(f"  - Sub-tasks: {issue_counts['Sub-task']}")
        print("\n" + "="*70 + "\n")
        
        return summary


def main():
    """
    Main execution function.
    """
    # Path to the JSON structure file
    script_dir = os.path.dirname(os.path.abspath(__file__))
    json_file = os.path.join(script_dir, 'jira_issues_structure.json')
    
    if not os.path.exists(json_file):
        print(f"Error: JSON file not found at {json_file}")
        sys.exit(1)
    
    # Create Jira issue creator
    creator = JiraIssueCreator()
    
    # Process the hierarchy and create issues
    summary = creator.process_hierarchy(json_file)
    
    # Save summary report
    summary_file = os.path.join(script_dir, 'jira_creation_summary.json')
    with open(summary_file, 'w') as f:
        json.dump(summary, f, indent=2)
    
    print(f"Summary report saved to: {summary_file}")
    print("\nNOTE: This is a simulation. To create actual Jira issues:")
    print("1. Install the Jira library: pip install jira")
    print("2. Set environment variables: JIRA_URL, JIRA_USERNAME, JIRA_API_TOKEN")
    print("3. Uncomment the Jira API calls in the script")
    print("4. Ensure your Jira project supports the issue types: Feature, Epic, Story, Sub-task\n")


if __name__ == '__main__':
    main()
