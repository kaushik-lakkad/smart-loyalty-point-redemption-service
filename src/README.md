# Jira Issue Creation for Loyalty Rewards Module

## Overview
This package contains the automated Jira issue creation system for the **Smart Loyalty Point Redemption** feature (REQ-LR-2026). The system analyzes the Business Requirement Document and generates a complete hierarchy of Jira issues with proper parent-child linking.

## Generated Files

### 1. `jira_issues_structure.json`
Complete JSON representation of the Jira issue hierarchy:
- **1 Feature**: Smart Loyalty Point Redemption - E-Commerce Checkout Enhancements
- **3 Epics**:
  - Loyalty Points Eligibility and Validation
  - Point Conversion and Redemption Processing
  - Business Rules and Constraints Implementation
- **10 Stories**: User-facing features with acceptance criteria
- **27 Sub-tasks**: Technical implementation tasks

### 2. `create_jira_issues.py`
Python script that creates Jira issues via API with:
- Automatic parent-child linking (Feature → Epic → Story → Sub-task)
- Priority assignment based on business urgency
- Detailed descriptions with user stories and acceptance criteria
- Summary reporting

### 3. `jira_creation_summary.json`
Execution summary report containing:
- Project key (ECOM)
- Total issues created (41)
- Breakdown by issue type
- Complete list of created issues with keys and parent links

## Issue Hierarchy Structure

```
ECOM-1 (Feature) Smart Loyalty Point Redemption
├── ECOM-2 (Epic) Loyalty Points Eligibility and Validation
│   ├── ECOM-3 (Story) Display Redeem Points Option for Eligible Users
│   │   ├── ECOM-4 (Sub-task) Create API endpoint to fetch user loyalty point balance
│   │   ├── ECOM-5 (Sub-task) Implement frontend eligibility check logic
│   │   └── ECOM-6 (Sub-task) Write unit tests for eligibility logic
│   ├── ECOM-7 (Story) Validate Point Balance Before Redemption
│   │   ├── ECOM-8 (Sub-task) Add server-side balance validation
│   │   └── ECOM-9 (Sub-task) Create error handling for insufficient balance
│   └── ECOM-10 (Story) Enforce Cart Minimum for Point Redemption
│       ├── ECOM-11 (Sub-task) Implement cart subtotal validation logic
│       └── ECOM-12 (Sub-task) Update UI to show minimum cart requirement
├── ECOM-13 (Epic) Point Conversion and Redemption Processing
│   ├── ECOM-14 (Story) Apply Point-to-Dollar Conversion Rate
│   │   ├── ECOM-15 (Sub-task) Create conversion calculation service
│   │   ├── ECOM-16 (Sub-task) Display conversion preview in UI
│   │   └── ECOM-17 (Sub-task) Write unit tests for conversion logic
│   ├── ECOM-18 (Story) Enforce Maximum Redemption Limit
│   │   ├── ECOM-19 (Sub-task) Add maximum redemption validation
│   │   └── ECOM-20 (Sub-task) Update UI with maximum limit indicator
│   └── ECOM-21 (Story) Handle Partial Payment with Secondary Method
│       ├── ECOM-22 (Sub-task) Calculate remaining balance after point application
│       ├── ECOM-23 (Sub-task) Integrate secondary payment method selection
│       ├── ECOM-24 (Sub-task) Implement dual payment processing
│       └── ECOM-25 (Sub-task) Add rollback logic for failed partial payments
└── ECOM-26 (Epic) Business Rules and Constraints Implementation
    ├── ECOM-27 (Story) Restrict Point Usage for Shipping and Taxes
    │   ├── ECOM-28 (Sub-task) Update discount calculation to exclude shipping and taxes
    │   └── ECOM-29 (Sub-task) Update order summary display
    ├── ECOM-30 (Story) Implement Point Refund for Canceled Orders
    │   ├── ECOM-31 (Sub-task) Create point refund service
    │   ├── ECOM-32 (Sub-task) Implement refund notification system
    │   └── ECOM-33 (Sub-task) Add point transaction audit logging
    ├── ECOM-34 (Story) Implement Point Expiration Logic
    │   ├── ECOM-35 (Sub-task) Add expiration date tracking to point records
    │   ├── ECOM-36 (Sub-task) Create scheduled job for point expiration
    │   ├── ECOM-37 (Sub-task) Implement FIFO redemption logic
    │   └── ECOM-38 (Sub-task) Create expiration warning notification
    └── ECOM-39 (Story) Prevent Earning Points on Point-Redeemed Transactions
        ├── ECOM-40 (Sub-task) Update point earning logic to check for redemption
        └── ECOM-41 (Sub-task) Add UI disclaimer about point earning restriction
```

## Business Requirements Mapped to Jira

### Functional Requirements Coverage

| Requirement | Jira Stories |
|-------------|-------------|
| F-01: Eligibility (500 points minimum) | ECOM-3 |
| F-02: Conversion Rate (100 points = $1) | ECOM-14 |
| F-03: Maximum Redemption (5,000 points) | ECOM-18 |
| F-04: Balance Validation | ECOM-7 |
| F-05: Cart Minimum ($20) | ECOM-10 |
| F-06: Partial Payment | ECOM-21 |
| F-07: Refund Policy | ECOM-30 |

### Business Rules Coverage

| Rule | Jira Stories |
|------|-------------|
| Points cannot pay shipping/taxes | ECOM-27 |
| Points expire after 12 months | ECOM-34 |
| No earning points on redeemed transactions | ECOM-39 |

## Priority Distribution

- **High Priority**: 15 issues (Core functionality and validation)
- **Medium Priority**: 20 issues (Business rules and supporting features)
- **Low Priority**: 6 issues (UI enhancements and notifications)

## How to Use

### Simulation Mode (Current)
The script is currently in simulation mode and generates a preview of Jira issues without connecting to an actual Jira instance.

```bash
python3 create_jira_issues.py
```

### Production Mode (Actual Jira Creation)

To create actual Jira issues:

1. **Install Jira Python Library**
   ```bash
   pip install jira
   ```

2. **Set Environment Variables**
   ```bash
   export JIRA_URL="https://your-domain.atlassian.net"
   export JIRA_USERNAME="your-email@example.com"
   export JIRA_API_TOKEN="your-api-token"
   ```

3. **Generate Jira API Token**
   - Go to: https://id.atlassian.com/manage-profile/security/api-tokens
   - Click "Create API token"
   - Copy the token and use it as JIRA_API_TOKEN

4. **Uncomment API Calls**
   - Open `create_jira_issues.py`
   - Uncomment the Jira client initialization (lines 37-41)
   - Uncomment the actual issue creation calls in each method

5. **Verify Jira Project Configuration**
   - Ensure your Jira project supports these issue types:
     - Feature (or Initiative)
     - Epic
     - Story
     - Sub-task
   - Verify the project key matches (default: ECOM)

6. **Run the Script**
   ```bash
   python3 create_jira_issues.py
   ```

## Output Files

After execution, the following files are generated:

- `jira_creation_summary.json`: Detailed report of all created issues
- Console output with visual hierarchy and creation status

## Key Features

✅ **Automated Hierarchy**: Maintains proper parent-child relationships across all levels

✅ **Smart Prioritization**: Assigns priorities based on business urgency from BRD

✅ **Detailed Descriptions**: Each story includes:
   - User story format (As a... I want... So that...)
   - Acceptance criteria as bulleted lists
   - Clear technical descriptions for sub-tasks

✅ **Traceability**: Every requirement from the BRD is mapped to specific Jira issues

✅ **Status Tracking**: Summary report shows project key and issue counts by type

## Limitations

❌ **Cannot modify workflows**: Does not change Jira board settings or transitions

❌ **Cannot manage users**: Does not create accounts or auto-assign to team members

❌ **Cannot delete issues**: Only creates; no cleanup functionality to prevent data loss

❌ **Custom fields**: May require manual configuration for project-specific custom fields

## Next Steps

1. Review the generated `jira_issues_structure.json` for accuracy
2. Adjust priorities or descriptions as needed
3. Configure Jira credentials for production use
4. Run the script to create actual Jira issues
5. Assign team members to specific stories and sub-tasks
6. Set up sprint planning and begin development

## Support

For issues or questions:
- Review the BRD: `../files/BusinessDoc.docx`
- Check the summary report: `jira_creation_summary.json`
- Verify Jira API connectivity and permissions

---

**Generated by**: Jira-Orchestrator-Agent  
**Feature ID**: REQ-LR-2026  
**Project**: E-Commerce Checkout Enhancements  
**Total Issues**: 41 (1 Feature, 3 Epics, 10 Stories, 27 Sub-tasks)
