def log = new File(basedir, 'build.log').text
assert log.contains('javax.validation:validation-api:jar:2.0.1.Final') : 'la dépendance refusée doit apparaître dans le log'
assert log.toLowerCase().contains('banned') : 'l\'échec doit venir de la règle bannedDependencies'
return true
