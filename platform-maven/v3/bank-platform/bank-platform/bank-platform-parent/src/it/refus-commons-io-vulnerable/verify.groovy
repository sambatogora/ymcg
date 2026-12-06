// Le build doit échouer À CAUSE de la règle de sécurité, pas pour une autre raison
def log = new File(basedir, 'build.log').text
assert log.contains('commons-io:commons-io:jar:2.6') : 'la dépendance refusée doit apparaître dans le log'
assert log.toLowerCase().contains('banned') : 'l\'échec doit venir de la règle bannedDependencies'
return true
