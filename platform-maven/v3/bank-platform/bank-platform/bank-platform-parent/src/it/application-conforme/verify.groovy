// Versions effectivement résolues : celles de la plateforme, sans aucune <version> dans le POM de l'application
def deps = new File(basedir, 'target/deps.txt').text
assert deps.contains('org.apache.commons:commons-lang3:jar:3.18.0') : 'commons-lang3 doit être surchargée en 3.18.0 (CVE-2025-48924)'
assert deps.contains('commons-io:commons-io:jar:2.22.0') : 'commons-io doit venir de la plateforme'
assert deps.contains('com.google.guava:guava:jar:33.8.0-jre') : 'guava doit venir de la plateforme'

// Lombok a bien été exécuté comme processeur d'annotations (getter généré, utilisé par le test)
assert new File(basedir, 'target/classes/com/bank/it/Iban.class').exists()

// SBOM CycloneDX généré
assert new File(basedir, 'target/classes/META-INF/sbom/application.cdx.json').exists() : 'SBOM absent'

return true
