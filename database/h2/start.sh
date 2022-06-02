rm ~/h2db1.mv.db* 
java -cp resources/h2*.jar org.h2.tools.Server -tcp -tcpPort 9555 -pg -web -ifNotExists
