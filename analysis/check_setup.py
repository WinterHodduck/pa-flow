# 분석 준비 확인용: DB에 접속해서 문서가 몇 건인지 세어 봄
from getpass import getpass  # 비밀번호를 칠 때 화면에 보이지 않게 해 주는 도구

import matplotlib
import pandas as pd
from sqlalchemy import URL, create_engine

print("pandas", pd.__version__, "/ matplotlib", matplotlib.__version__)

# DB 접속 정보. 비밀번호는 파일에 적지 않고 실행할 때 입력 (GitHub에 올라가지 않게)
url = URL.create(
    "mysql+mysqlconnector",
    username="paflow_app",
    password=getpass("paflow_app 비밀번호: "),
    host="127.0.0.1",
    port=3307,
    database="paflow",
)
engine = create_engine(url)

# read_sql: SQL을 실행해서 결과를 표(DataFrame)로 받음
df = pd.read_sql("SELECT status, COUNT(*) AS cnt FROM approval_document GROUP BY status", engine)
print(df)
