// Message de la règle Enforcer (différent de l'avertissement standard de Maven sur les doublons)
def log = new File(basedir, 'build.log').text
assert log.contains('duplicate dependency declaration') : 'l\'échec doit venir de la règle banDuplicatePomDependencyVersions'
return true
