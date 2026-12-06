def log = new File(basedir, 'build.log').text
assert log.contains('org.apache.logging.log4j:log4j-core:jar:2.14.1') : 'la dépendance refusée doit apparaître dans le log'
assert log.toLowerCase().contains('banned') : 'l\'échec doit venir de la règle bannedDependencies'
return true
