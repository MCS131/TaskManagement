# タスク管理システム

JavaFX と SQLite を使用したデスクトップタスク管理システムです。

<br>

## 概要

このアプリケーションは、日々のタスクを効率的に管理するためのシンプルで使いやすいツールです。タスクの作成、編集、削除、検索、フィルタリング機能を備え、優先度やステータスに基づいてタスクを整理できます。

<br>

## 主な機能

### タスク管理
- **タスクのCRUD操作** - 作成・読み取り・更新・削除
- **優先度設定** - 高・中・低の3段階
- **ステータス管理** - 未着手・進行中・完了
- **期限設定** - カレンダーから選択可能
- **詳細説明** - タスクの詳細情報を記録

### 検索・フィルタリング
- **タイトル検索** - キーワードによるリアルタイム検索
- **ステータスフィルター** - ステータス別に表示
- **優先度フィルター** - 優先度別に表示
- **期限切れ表示** - 期限切れタスクを自動で強調

### データ管理
- **SQLiteデータベース** - ローカルストレージによる永続化
- **自動保存** - 操作時に自動的にデータベースへ保存
- **統計情報** - タスクの状態を一目で確認

<br>

## 技術スタック

- **言語**: Java 21
- **UI フレームワーク**: JavaFX 21
- **データベース**: SQLite 3.45
- **ビルドツール**: Maven 3.x
- **IDE**: Eclipse / IntelliJ IDEA / NetBeans

<br>

## プロジェクト構成

```
TaskManagementApp/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/taskmanager/
│   │   │       ├── Main.java                    # エントリーポイント
│   │   │       ├── controller/
│   │   │       │   └── TaskController.java      # ビジネスロジック
│   │   │       ├── model/
│   │   │       │   └── Task.java                # タスクモデル
│   │   │       ├── dao/
│   │   │       │   └── TaskDAO.java             # データアクセス層
│   │   │       ├── database/
│   │   │       │   └── DBManager.java     # DB接続管理
│   │   │       └── view/
│   │   │           └── TaskView.java            # UIビュー
│   │   └── resources/
│   │       └── styles.css                       # CSSスタイル
├── docs/
│   └── screenshots/                             # スクリーンショット
├── pom.xml                                      # Maven設定
├── .gitignore
└── README.md
```

<br>

## データベース構造

### tasks テーブル

| カラム名 | データ型 | 説明 |
|---------|---------|------|
| id | INTEGER | 主キー (自動採番) |
| title | TEXT | タスクタイトル (必須) |
| description | TEXT | 詳細説明 |
| priority | TEXT | 優先度 (高/中/低) |
| status | TEXT | ステータス (未着手/進行中/完了) |
| due_date | TEXT | 期限 (YYYY-MM-DD形式) |
| created_date | TEXT | 作成日 (YYYY-MM-DD形式) |

**インデックス**:
- idx_status (status列)
- idx_priority (priority列)
- idx_due_date (due_date列)

<br>

## セットアップ方法

### 必要な環境

1. **Java Development Kit (JDK) 21以降**
   - [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) または [OpenJDK](https://openjdk.org/)
   - インストール確認: `java -version`

2. **Apache Maven 3.6以降**
   - [Maven ダウンロード](https://maven.apache.org/download.cgi)
   - インストール確認: `mvn -version`

3. **Eclipse IDE** (または IntelliJ IDEA / NetBeans)
   - [Eclipse IDE for Java Developers](https://www.eclipse.org/downloads/)

<br>

### Eclipseでのインポート手順

#### 方法1: Mavenプロジェクトとしてインポート

1. **プロジェクトのダウンロード**
   ```bash
   git clone https://github.com/your-username/TaskManagementApp.git
   ```

2. **Eclipseで開く**
   - `File` → `Import` → `Maven` → `Existing Maven Projects`
   - `Root Directory` で プロジェクトフォルダを選択
   - `Finish` をクリック

3. **依存関係のダウンロード**
   - プロジェクトを右クリック → `Maven` → `Update Project`
   - 自動的に必要なライブラリがダウンロードされます

4. **実行**
   - `Main.java` を右クリック → `Run As` → `Java Application`

#### 方法2: コマンドラインから実行

```bash
# プロジェクトディレクトリに移動
cd TaskManagementApp

# 依存関係のダウンロードとビルド
mvn clean install

# アプリケーションの実行
mvn javafx:run
```

<br>

### 実行可能JARの作成

```bash
# JARファイルを作成
mvn clean package

# JARファイルの実行
java -jar target/TaskManagementApp-1.0.0.jar
```

<br>

## 使い方

### タスクの追加

1. 右側パネルの **「+ 新規タスク」** ボタンをクリック
2. フォームに情報を入力:
   - タスクタイトル (必須)
   - 詳細説明
   - 優先度 (高/中/低)
   - ステータス (未着手/進行中/完了)
   - 期限
3. **「追加」** ボタンをクリック

### タスクの編集

- テーブル内のタスクを **ダブルクリック**
- または、タスクを選択して **「編集」** ボタンをクリック

### タスクの削除

1. 削除したいタスクを選択
2. **「削除」** ボタンをクリック
3. 確認ダイアログで **「OK」** をクリック

### 検索・フィルタリング

- **検索**: 上部の検索フィールドにキーワードを入力
- **ステータスフィルター**: ドロップダウンからステータスを選択
- **優先度フィルター**: ドロップダウンから優先度を選択
- **リセット**: 「リセット」ボタンでフィルターをクリア

<br>

## 実装の工夫

### アーキテクチャパターン

**MVC (Model-View-Controller) パターン**を採用:
- **Model** (Task.java) - データ構造の定義
- **View** (TaskView.java) - UIとユーザーインタラクション
- **Controller** (TaskController.java) - ビジネスロジックとデータ操作の調整

### データアクセス層

**DAO (Data Access Object) パターン**を使用:
- データベース操作をDAOクラスに集約
- PreparedStatementによるSQLインジェクション対策
- リソースの適切なクローズ処理

### ユーザビリティ

- **色分け表示**: 優先度とステータスを視覚的に区別
- **期限切れ警告**: 期限切れタスクを赤色で強調表示
- **リアルタイム検索**: 入力と同時に検索結果を更新
- **統計情報**: タスクの状態を数値で表示
- **ダブルクリック編集**: 直感的な操作

### エラーハンディング

- データベース接続エラーの適切な処理
- ユーザー入力の検証
- わかりやすいエラーメッセージ表示

<br>

## トラブルシューティング

### JavaFXが見つからないエラー

**エラー**: `Error: JavaFX runtime components are missing`

**解決方法**:
```bash
# Mavenを使用して実行
mvn javafx:run

# または、VM引数を追加して実行
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar TaskManagementApp.jar
```

### データベースファイルが作成されない

- プロジェクトの実行ディレクトリに書き込み権限があることを確認
- `taskmanager.db` ファイルが自動的に作成されます
- 手動で削除する場合は、アプリケーション終了後に削除してください

### Eclipseでビルドエラー

1. プロジェクトを右クリック → `Maven` → `Update Project`
2. `Project` → `Clean`
3. 再度ビルドを実行

<br>

## 今後の拡張予定

- [ ] タスクのカテゴリ・タグ機能
- [ ] タスクの添付ファイル対応
- [ ] リマインダー・通知機能
- [ ] データのエクスポート (CSV/Excel)
- [ ] ダークモード対応
- [ ] 複数ユーザー対応
- [ ] タスクの共有機能

<br>

## 作成者

個人プロジェクトとして開発

<br>

## ライセンス

このプロジェクトは学習・ポートフォリオ用です。

<br>

## スクリーンショット

### メイン画面
- docs/screenshots/menu.png

### タスク追加ダイアログ
- docs/screenshots/task.png

### テーブル画面
- docs/screenshots/table.png
