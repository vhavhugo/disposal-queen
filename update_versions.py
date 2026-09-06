import re

toml_path = '/Users/tiic/AndroidStudioProjects/DisposalQueen/gradle/libs.versions.toml'
report_path = '/Users/tiic/AndroidStudioProjects/DisposalQueen/app/build/intermediates/lint_intermediate_text_report/debug/lintReportDebug/lint-results-debug.txt'

with open(report_path, 'r') as f:
    report = f.read()

updates = {}
for line in report.splitlines():
    if "is available:" in line and "A newer version of" in line:
        m = re.search(r'than (.+?) is available: (.+?) \[', line)
        if m:
            old_v = m.group(1).strip()
            new_v = m.group(2).strip()
            if old_v and new_v:
                updates[old_v] = new_v

with open(toml_path, 'r') as f:
    content = f.read()

for old_v, new_v in updates.items():
    # Only replace if the old version is exactly matched in quotes
    content = content.replace(f'"{old_v}"', f'"{new_v}"')

with open(toml_path, 'w') as f:
    f.write(content)

