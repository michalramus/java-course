module ovh.ramus.common {
    requires static lombok;
    requires java.logging;
    requires org.apache.logging.log4j;
    
    exports ovh.ramus.rivers.common;
    exports ovh.ramus.rivers.common.interfaces;
}
