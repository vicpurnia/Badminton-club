package com.vinayak.badminton.nativepreview;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Read at most four 128 KiB slices per row. Reassemble before decoding UTF-8. */
public final class MetaParts25 {
 public byte[] archive,inventory,legacy,periods;
 static final int STEP=131072;
 static final class Field {
  ByteArrayOutputStream data;
  void append(byte[] bytes){
   if(bytes==null)return;
   if(data==null)data=new ByteArrayOutputStream(bytes.length);
   data.write(bytes,0,bytes.length);
  }
  String text(){return data==null?null:new String(data.toByteArray(),StandardCharsets.UTF_8);}
 }
 private static boolean more(byte[] b){return b!=null&&b.length==STEP;}
 static LedgerMeta read(LedgerDao dao){
  LedgerMeta meta=dao.header25();if(meta==null)return null;
  Field a=new Field(),i=new Field(),l=new Field(),p=new Field();
  for(int offset=1;;offset=Math.addExact(offset,STEP)){
   MetaParts25 batch=dao.parts25(offset);
   if(batch==null)throw new IllegalStateException("Ledger metadata changed while reading");
   a.append(batch.archive);i.append(batch.inventory);l.append(batch.legacy);p.append(batch.periods);
   if(!more(batch.archive)&&!more(batch.inventory)&&!more(batch.legacy)&&!more(batch.periods))break;
  }
  meta.sourceLedgerJson=a.text();meta.inventoryStockJson=i.text();
  meta.legacyTotalsJson=l.text();meta.periodsJson=p.text();
  return meta;
 }
}
