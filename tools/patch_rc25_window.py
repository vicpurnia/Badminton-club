from pathlib import Path
import re,shutil
app=Path("app/src/main/java/com/vinayak/badminton/nativepreview")
dao=app/"LedgerDao.java"
s=dao.read_text()
assert 'interface LedgerDao' in s
shutil.copyfile("src/premium/v29/MetaParts25.java",app/"MetaParts25.java")
query="SELECT * FROM ledger_meta WHERE `key`='active' LIMIT 1"
assert s.count(query)==1
i=s.rindex('@',0,s.index(query))
j=s.index(';',s.index(query))+1
assert re.search(r'LedgerMeta\s+meta\s*\(\s*\)\s*;',s[i:j]),s[i:j]
# Nothing is written or migrated. Bound each cursor result, including optional JSON.
s=s[:i]+'''@androidx.room.Query("SELECT `key`,openingMonth,club,receiptPrefix,importSha256,sourceFileFormat,openingBalance,"
  +"CAST(NULL AS TEXT) AS sourceLedgerJson, CAST(NULL AS TEXT) AS inventoryStockJson, "
  +"CAST(NULL AS TEXT) AS legacyTotalsJson, CAST(NULL AS TEXT) AS periodsJson "
  +"FROM ledger_meta WHERE `key`='active' LIMIT 1")
 LedgerMeta header25();
 @androidx.room.Query("SELECT CASE WHEN sourceLedgerJson IS NULL THEN NULL ELSE coalesce(substr(CAST(sourceLedgerJson AS BLOB),:pos,131072),CAST('' AS BLOB)) END AS archive, "
  +"CASE WHEN inventoryStockJson IS NULL THEN NULL ELSE coalesce(substr(CAST(inventoryStockJson AS BLOB),:pos,131072),CAST('' AS BLOB)) END AS inventory, "
  +"CASE WHEN legacyTotalsJson IS NULL THEN NULL ELSE coalesce(substr(CAST(legacyTotalsJson AS BLOB),:pos,131072),CAST('' AS BLOB)) END AS legacy, "
  +"CASE WHEN periodsJson IS NULL THEN NULL ELSE coalesce(substr(CAST(periodsJson AS BLOB),:pos,131072),CAST('' AS BLOB)) END AS periods "
  +"FROM ledger_meta WHERE `key`='active' LIMIT 1")
 MetaParts25 parts25(int pos);
 @androidx.room.Transaction
 default LedgerMeta meta(){return MetaParts25.read(this);}'''+s[j:]
dao.write_text(s)
print("Bounded read of existing metadata in a single transaction. Table and schema unchanged.")
