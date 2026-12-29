"""Run python3 check_db.py at the project root. Uses an isolated SQLite database."""
import re, sqlite3, pathlib
src = next(pathlib.Path("app/src/main/java").rglob("Store.kt")).read_text()
db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
for ddl in re.findall(r'db.execSQL\("(CREATE TABLE [^"]+)"',src):
    db.execute(ddl)
db.execute("INSERT INTO jobs VALUES(1,'Atlas','Kent','30 sn',8000,'Gezi')")
def failed(query):
    try:
        db.execute(query)
    except sqlite3.IntegrityError:
        return
    raise AssertionError(query)
failed("INSERT INTO bids(job,price) VALUES(1,0)")
failed("INSERT INTO bids(job,price) VALUES(2,500)")
db.execute("INSERT INTO bids(job,price) VALUES(1,7500)")
failed("INSERT INTO bids(job,price) VALUES(1,7200)")
failed("UPDATE bids SET status='invalid'")
update = re.search(r'"(UPDATE bids [^"]+)"',src)[1]
db.execute(update,('Reddedildi',1))
db.execute(update,('Kabul edildi',1))
assert db.execute("SELECT status FROM bids").fetchone()==('Reddedildi',)
db.execute("DELETE FROM jobs WHERE id=1")
assert db.execute("SELECT COUNT(*) FROM bids").fetchone()==(0,)
print("6 SQLite checks passed")
