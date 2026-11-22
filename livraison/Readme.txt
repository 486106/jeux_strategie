Pour lancer le projet : 
->Se placer dans le dossier livraison et lancer: 
./run.sh 

Pour lancer les tests: 
->Se placer dans le dossier livraison et lancer: 
mvn test

Compilation du fichier jar:
->Se placer dans le dossier livraison et lancer: 

java -jar dist/cc-sinfla1.jar

Génération de la javadoc:
->javadoc -d doc \
  -sourcepath src/main/java \
  -subpackages fr.unicaen.cc \
  -encoding UTF-8 \
  -docencoding UTF-8 \
  -charset UTF-8