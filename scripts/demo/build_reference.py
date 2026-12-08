"""Optional authoring utility; generated PDF is committed for dependency-free seeding.

Run with reportlab available. It is not an application/runtime dependency.
"""
from pathlib import Path
import json
from xml.sax.saxutils import escape
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak

ROOT = Path(__file__).resolve().parents[2]
data = json.loads(Path(__file__).with_name('content.json').read_text(encoding='utf-8'))
path = ROOT / 'docs/demo/materials/reference-brief.pdf'
path.parent.mkdir(parents=True, exist_ok=True)
styles = getSampleStyleSheet()
styles['Title'].textColor = colors.HexColor('#49352B')
styles['BodyText'].leading = 15
styles['BodyText'].spaceAfter = 9
styles['Heading2'].spaceBefore = 12
story = []


def paragraph(text, style='BodyText'):
    story.append(Paragraph(escape(text), styles[style]))


paragraph('Independent Barista Coaching Reference', 'Title')
paragraph('BREWSKILL | LOCAL DEMONSTRATION | 8 DECEMBER 2026', 'Heading3')
paragraph('Original learning brief. This material is not an SCA-accredited course, a competition rulesheet or an official WCC qualification. All named performance scenarios are illustrative.')
paragraph('Observe before interpreting', 'Heading2')
paragraph('A reference photograph can show espresso components, a finished milk pattern or a pour-over station. It cannot verify hidden temperature, hygiene, timing or tasting results. Record only visible observations and identify what an in-person trainer must verify.')
paragraph('Keep the context with the method', 'Heading2')
paragraph('Use the actual equipment instructions and identify the recipe chosen for each exercise. A manufacturer example or a competition requirement does not establish a universal cafe recipe. Separate an observed sensory description from a personal preference.')
paragraph('Use original coaching criteria', 'Heading2')
paragraph('Each skill has three observable criteria. Internal coaching bands distinguish incomplete work (0-59), developing work (60-79) and independent work (80-100). These numbers assess the trainee scenario; they are not official sensory intensity or coffee-quality scales.')
paragraph('Understand application results', 'Heading2')
paragraph('Training progress counts distinct required skills with completed assessments. UC06 uses latest per-skill criterion results with equal hierarchy means. The existing UC05/UC07 path uses the historical mean of submitted assessment totals and its existing eligibility boundary of 80. Completion, competency scores and certificate issuance are separate actions.')
paragraph('Review topics', 'Heading2')
for group in data['groups']:
    paragraph(group['name'] + ': ' + '; '.join(s['name'] for s in group['skills']) + '.')
story.append(PageBreak())
paragraph('Verified reading and evidence boundaries', 'Title')
paragraph('Read together with docs/demo/COFFEE_CONTENT_SOURCES.md. Sources were checked on 8 December 2026. WCC technical rules are not used where the rule document was unavailable.')
for key, url in data['sources'].items():
    paragraph(key, 'Heading2')
    paragraph(url)
paragraph('Illustrative media attribution', 'Heading2')
for media in data['media'] + data.get('extraMedia', []):
    paragraph(media['credit'])
paragraph('These unchanged photographs and video are illustrative artifacts, not performances by the named demo account holders. Attribution is also retained in each uploaded evidence record.')


def footer(canvas, document):
    canvas.setFont('Helvetica', 8)
    canvas.setFillColor(colors.HexColor('#78716C'))
    canvas.drawString(42, 25, 'BrewSkill independent local demo - not external accreditation')
    canvas.drawRightString(A4[0] - 42, 25, str(document.page))


SimpleDocTemplate(str(path), pagesize=A4, rightMargin=42, leftMargin=42,
                  topMargin=36, bottomMargin=42, title='BrewSkill independent coaching reference',
                  author='BrewSkill', invariant=1).build(story, onFirstPage=footer, onLaterPages=footer)
print(path)
