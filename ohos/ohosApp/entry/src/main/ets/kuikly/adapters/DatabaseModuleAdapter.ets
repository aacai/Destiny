import { util } from '@kit.ArkTS';
import { relationalStore } from '@kit.ArkData';
import { KRAny, KuiklyRenderBaseModule, KuiklyRenderCallback } from '@kuikly-open/render';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x0000;
const TAG = 'DestinyDb';
const DB_NAME = 'destiny.db';
const TABLE = 'Profile';

const CREATE_TABLE = `
CREATE TABLE IF NOT EXISTS Profile (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  gender TEXT NOT NULL,
  birthdayType TEXT NOT NULL,
  birthday TEXT NOT NULL,
  timeIndex INTEGER NOT NULL,
  isLeapMonth INTEGER NOT NULL DEFAULT 0,
  fixLeap INTEGER NOT NULL DEFAULT 1,
  solarDateDisplay TEXT NOT NULL DEFAULT '',
  baziSummary TEXT NOT NULL DEFAULT '',
  longitude REAL,
  latitude REAL,
  clockHour INTEGER,
  clockMinute INTEGER,
  qizhengPanZhi TEXT NOT NULL DEFAULT '',
  note TEXT NOT NULL DEFAULT '',
  caseType TEXT NOT NULL DEFAULT 'bazi',
  payload TEXT NOT NULL DEFAULT '',
  groupName TEXT NOT NULL DEFAULT '默认',
  createdAt INTEGER NOT NULL,
  updatedAt INTEGER NOT NULL
)`;

const COLUMNS: string[] = [
  'id', 'name', 'gender', 'birthdayType', 'birthday', 'timeIndex',
  'isLeapMonth', 'fixLeap', 'solarDateDisplay', 'baziSummary',
  'longitude', 'latitude', 'clockHour', 'clockMinute',
  'qizhengPanZhi', 'note', 'caseType', 'payload', 'groupName',
  'createdAt', 'updatedAt',
];

interface ProfileRecord {
  id: string;
  name: string;
  gender: string;
  birthdayType: string;
  birthday: string;
  timeIndex: number;
  isLeapMonth: number;
  fixLeap: number;
  solarDateDisplay: string;
  baziSummary: string;
  longitude: number | null;
  latitude: number | null;
  clockHour: number | null;
  clockMinute: number | null;
  qizhengPanZhi: string;
  note: string;
  caseType: string;
  payload: string;
  groupName: string;
  createdAt: number;
  updatedAt: number;
}

/** 档案库：@ohos.data.relationalStore，表结构与主应用 Room Profile 对齐。 */
export class DatabaseModuleAdapter extends KuiklyRenderBaseModule {
  static readonly MODULE_NAME = 'KRDatabaseModule';

  private store: relationalStore.RdbStore | null = null;
  private opening: Promise<relationalStore.RdbStore> | null = null;

  syncMode(): boolean {
    return false;
  }

  call(method: string, params: KRAny, callback: KuiklyRenderCallback | null): KRAny {
    this.open().then((store) => {
      switch (method) {
        case 'selectAll':
          this.selectAll(store, callback);
          break;
        case 'insert':
          this.upsert(store, params as string, callback, false);
          break;
        case 'update':
          this.upsert(store, params as string, callback, true);
          break;
        case 'deleteById':
          this.deleteById(store, params as string, callback);
          break;
        default:
          callback?.({ ok: false, error: `unknown method: ${method}` });
      }
    }).catch((err: Error) => {
      hilog.error(DOMAIN, TAG, 'open failed: %{public}s', err.message);
      callback?.({ ok: false, error: err.message });
    });
    return null;
  }

  private open(): Promise<relationalStore.RdbStore> {
    if (this.store) {
      return Promise.resolve(this.store);
    }
    if (this.opening) {
      return this.opening;
    }
    const context = this.controller?.getUIAbilityContext();
    if (!context) {
      return Promise.reject(new Error('UIAbilityContext unavailable'));
    }
    const config: relationalStore.StoreConfig = {
      name: DB_NAME,
      securityLevel: relationalStore.SecurityLevel.S1,
    };
    this.opening = relationalStore.getRdbStore(context, config).then((store) => {
      return store.executeSql(CREATE_TABLE).then(() => {
        this.store = store;
        return store;
      });
    });
    return this.opening;
  }

  private selectAll(store: relationalStore.RdbStore, callback: KuiklyRenderCallback | null): void {
    store.querySql(`SELECT * FROM ${TABLE} ORDER BY updatedAt DESC`)
      .then((resultSet) => {
        const items: Array<ProfileRecord> = [];
        while (resultSet.goToNextRow()) {
          const row: ProfileRecord = {
            id: resultSet.getString(resultSet.getColumnIndex('id')),
            name: resultSet.getString(resultSet.getColumnIndex('name')),
            gender: resultSet.getString(resultSet.getColumnIndex('gender')),
            birthdayType: resultSet.getString(resultSet.getColumnIndex('birthdayType')),
            birthday: resultSet.getString(resultSet.getColumnIndex('birthday')),
            timeIndex: resultSet.getLong(resultSet.getColumnIndex('timeIndex')),
            isLeapMonth: resultSet.getLong(resultSet.getColumnIndex('isLeapMonth')),
            fixLeap: resultSet.getLong(resultSet.getColumnIndex('fixLeap')),
            solarDateDisplay: resultSet.getString(resultSet.getColumnIndex('solarDateDisplay')),
            baziSummary: resultSet.getString(resultSet.getColumnIndex('baziSummary')),
            longitude: resultSet.isColumnNull(resultSet.getColumnIndex('longitude')) ? null : resultSet.getDouble(resultSet.getColumnIndex('longitude')),
            latitude: resultSet.isColumnNull(resultSet.getColumnIndex('latitude')) ? null : resultSet.getDouble(resultSet.getColumnIndex('latitude')),
            clockHour: resultSet.isColumnNull(resultSet.getColumnIndex('clockHour')) ? null : resultSet.getLong(resultSet.getColumnIndex('clockHour')),
            clockMinute: resultSet.isColumnNull(resultSet.getColumnIndex('clockMinute')) ? null : resultSet.getLong(resultSet.getColumnIndex('clockMinute')),
            qizhengPanZhi: resultSet.getString(resultSet.getColumnIndex('qizhengPanZhi')),
            note: resultSet.getString(resultSet.getColumnIndex('note')),
            caseType: resultSet.getString(resultSet.getColumnIndex('caseType')),
            payload: resultSet.getString(resultSet.getColumnIndex('payload')),
            groupName: resultSet.getString(resultSet.getColumnIndex('groupName')),
            createdAt: resultSet.getLong(resultSet.getColumnIndex('createdAt')),
            updatedAt: resultSet.getLong(resultSet.getColumnIndex('updatedAt')),
          };
          items.push(row);
        }
        resultSet.close();
        callback?.({ ok: true, items: JSON.stringify(items) });
      })
      .catch((err: Error) => {
        hilog.error(DOMAIN, TAG, 'selectAll failed: %{public}s', err.message);
        callback?.({ ok: false, error: err.message });
      });
  }

  private upsert(
    store: relationalStore.RdbStore,
    raw: string,
    callback: KuiklyRenderCallback | null,
    updateOnly: boolean,
  ): void {
    const p = JSON.parse(raw) as ProfileRecord;
    const now = Date.now();
    const id = (updateOnly || (p.id && p.id.length > 0)) ? p.id : util.generateRandomUUID();
    const bucket: relationalStore.ValuesBucket = {
      id: id,
      name: p.name,
      gender: p.gender,
      birthdayType: p.birthdayType,
      birthday: p.birthday,
      timeIndex: p.timeIndex,
      isLeapMonth: p.isLeapMonth ? 1 : 0,
      fixLeap: p.fixLeap ? 1 : 0,
      solarDateDisplay: p.solarDateDisplay ?? '',
      baziSummary: p.baziSummary ?? '',
      longitude: p.longitude ?? null,
      latitude: p.latitude ?? null,
      clockHour: p.clockHour ?? null,
      clockMinute: p.clockMinute ?? null,
      qizhengPanZhi: p.qizhengPanZhi ?? '',
      note: p.note ?? '',
      caseType: p.caseType ?? 'bazi',
      payload: p.payload ?? '',
      groupName: p.groupName ?? '默认',
      updatedAt: now,
    };
    const predicates = new relationalStore.RdbPredicates(TABLE);
    if (!updateOnly) bucket['createdAt'] = now;
    predicates.equalTo('id', id);
    const task: Promise<number> = updateOnly
      ? Promise.resolve(store.update(bucket, predicates))
      : store.insert(TABLE, bucket);
    task.then((count: number) => {
      if (updateOnly && count === 0) {
        callback?.({ ok: false, error: '命例已不存在' });
        return;
      }
      callback?.({ ok: true, id: id });
    }).catch((err: Error) => {
      hilog.error(DOMAIN, TAG, 'upsert failed: %{public}s', err.message);
      callback?.({ ok: false, error: err.message });
    });
  }

  private deleteById(
    store: relationalStore.RdbStore,
    raw: string,
    callback: KuiklyRenderCallback | null,
  ): void {
    const id = (JSON.parse(raw) as ProfileRecord).id;
    const predicates = new relationalStore.RdbPredicates(TABLE);
    predicates.equalTo('id', id);
    store.delete(predicates).then(() => {
      callback?.({ ok: true });
    }).catch((err: Error) => {
      hilog.error(DOMAIN, TAG, 'delete failed: %{public}s', err.message);
      callback?.({ ok: false, error: err.message });
    });
  }

  onDestroy(): void {
    this.store?.close();
    this.store = null;
    this.opening = null;
  }
}
