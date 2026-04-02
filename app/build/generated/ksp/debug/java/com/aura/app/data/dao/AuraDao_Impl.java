package com.aura.app.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.aura.app.data.model.AppSession;
import com.aura.app.data.model.FocusSession;
import com.aura.app.data.model.HabitLoop;
import com.aura.app.data.model.Insight;
import com.aura.app.data.model.Interruption;
import com.aura.app.data.model.UserEvent;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AuraDao_Impl implements AuraDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserEvent> __insertionAdapterOfUserEvent;

  private final EntityInsertionAdapter<AppSession> __insertionAdapterOfAppSession;

  private final EntityInsertionAdapter<Insight> __insertionAdapterOfInsight;

  private final EntityInsertionAdapter<HabitLoop> __insertionAdapterOfHabitLoop;

  private final EntityInsertionAdapter<FocusSession> __insertionAdapterOfFocusSession;

  private final EntityInsertionAdapter<Interruption> __insertionAdapterOfInterruption;

  private final SharedSQLiteStatement __preparedStmtOfClearEvents;

  private final SharedSQLiteStatement __preparedStmtOfClearSessions;

  private final SharedSQLiteStatement __preparedStmtOfClearInsights;

  public AuraDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserEvent = new EntityInsertionAdapter<UserEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `user_events` (`id`,`timestamp`,`eventType`,`appPackage`,`metadataJson`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEvent entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindString(3, entity.getEventType());
        if (entity.getAppPackage() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getAppPackage());
        }
        if (entity.getMetadataJson() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getMetadataJson());
        }
      }
    };
    this.__insertionAdapterOfAppSession = new EntityInsertionAdapter<AppSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `app_sessions` (`id`,`appPackage`,`startTime`,`endTime`,`totalScrolls`,`interactionCount`,`notificationCount`,`isLateNight`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getAppPackage());
        statement.bindLong(3, entity.getStartTime());
        statement.bindLong(4, entity.getEndTime());
        statement.bindLong(5, entity.getTotalScrolls());
        statement.bindLong(6, entity.getInteractionCount());
        statement.bindLong(7, entity.getNotificationCount());
        final int _tmp = entity.isLateNight() ? 1 : 0;
        statement.bindLong(8, _tmp);
      }
    };
    this.__insertionAdapterOfInsight = new EntityInsertionAdapter<Insight>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `insights` (`id`,`timestamp`,`type`,`score`,`title`,`description`,`severity`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Insight entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindString(3, entity.getType());
        statement.bindLong(4, entity.getScore());
        statement.bindString(5, entity.getTitle());
        statement.bindString(6, entity.getDescription());
        statement.bindString(7, entity.getSeverity());
      }
    };
    this.__insertionAdapterOfHabitLoop = new EntityInsertionAdapter<HabitLoop>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `habit_loops` (`id`,`sequencePackages`,`timestamp`,`loopDurationMs`,`triggerType`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HabitLoop entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSequencePackages());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindLong(4, entity.getLoopDurationMs());
        if (entity.getTriggerType() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getTriggerType());
        }
      }
    };
    this.__insertionAdapterOfFocusSession = new EntityInsertionAdapter<FocusSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `focus_sessions` (`id`,`startTime`,`endTime`,`currentAppPackage`,`expectedDurationMs`,`interrupted`,`interruptionCount`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FocusSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getStartTime());
        statement.bindLong(3, entity.getEndTime());
        if (entity.getCurrentAppPackage() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getCurrentAppPackage());
        }
        statement.bindLong(5, entity.getExpectedDurationMs());
        final int _tmp = entity.getInterrupted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getInterruptionCount());
      }
    };
    this.__insertionAdapterOfInterruption = new EntityInsertionAdapter<Interruption>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `interruptions` (`id`,`timestamp`,`interruptingPackage`,`interruptedAppPackage`,`wasTyping`,`timeToReturnMs`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Interruption entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindString(3, entity.getInterruptingPackage());
        statement.bindString(4, entity.getInterruptedAppPackage());
        final int _tmp = entity.getWasTyping() ? 1 : 0;
        statement.bindLong(5, _tmp);
        if (entity.getTimeToReturnMs() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getTimeToReturnMs());
        }
      }
    };
    this.__preparedStmtOfClearEvents = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM user_events";
        return _query;
      }
    };
    this.__preparedStmtOfClearSessions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM app_sessions";
        return _query;
      }
    };
    this.__preparedStmtOfClearInsights = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM insights";
        return _query;
      }
    };
  }

  @Override
  public Object insertEvent(final UserEvent event, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfUserEvent.insertAndReturnId(event);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSession(final AppSession session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfAppSession.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertInsight(final Insight insight, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInsight.insertAndReturnId(insight);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertHabitLoop(final HabitLoop loop,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfHabitLoop.insertAndReturnId(loop);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertFocusSession(final FocusSession session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFocusSession.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertInterruption(final Interruption interruption,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInterruption.insertAndReturnId(interruption);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearEvents(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearEvents.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearEvents.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearSessions(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearSessions.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearSessions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearInsights(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearInsights.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearInsights.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserEvent>> observeEvents() {
    final String _sql = "SELECT * FROM user_events ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_events"}, new Callable<List<UserEvent>>() {
      @Override
      @NonNull
      public List<UserEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfMetadataJson = CursorUtil.getColumnIndexOrThrow(_cursor, "metadataJson");
          final List<UserEvent> _result = new ArrayList<UserEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final String _tmpAppPackage;
            if (_cursor.isNull(_cursorIndexOfAppPackage)) {
              _tmpAppPackage = null;
            } else {
              _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            }
            final String _tmpMetadataJson;
            if (_cursor.isNull(_cursorIndexOfMetadataJson)) {
              _tmpMetadataJson = null;
            } else {
              _tmpMetadataJson = _cursor.getString(_cursorIndexOfMetadataJson);
            }
            _item = new UserEvent(_tmpId,_tmpTimestamp,_tmpEventType,_tmpAppPackage,_tmpMetadataJson);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<AppSession>> observeSessions() {
    final String _sql = "SELECT * FROM app_sessions ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"app_sessions"}, new Callable<List<AppSession>>() {
      @Override
      @NonNull
      public List<AppSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfTotalScrolls = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScrolls");
          final int _cursorIndexOfInteractionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "interactionCount");
          final int _cursorIndexOfNotificationCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationCount");
          final int _cursorIndexOfIsLateNight = CursorUtil.getColumnIndexOrThrow(_cursor, "isLateNight");
          final List<AppSession> _result = new ArrayList<AppSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpAppPackage;
            _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final int _tmpTotalScrolls;
            _tmpTotalScrolls = _cursor.getInt(_cursorIndexOfTotalScrolls);
            final int _tmpInteractionCount;
            _tmpInteractionCount = _cursor.getInt(_cursorIndexOfInteractionCount);
            final int _tmpNotificationCount;
            _tmpNotificationCount = _cursor.getInt(_cursorIndexOfNotificationCount);
            final boolean _tmpIsLateNight;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLateNight);
            _tmpIsLateNight = _tmp != 0;
            _item = new AppSession(_tmpId,_tmpAppPackage,_tmpStartTime,_tmpEndTime,_tmpTotalScrolls,_tmpInteractionCount,_tmpNotificationCount,_tmpIsLateNight);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Insight>> observeInsights() {
    final String _sql = "SELECT * FROM insights ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"insights"}, new Callable<List<Insight>>() {
      @Override
      @NonNull
      public List<Insight> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
          final List<Insight> _result = new ArrayList<Insight>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Insight _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpSeverity;
            _tmpSeverity = _cursor.getString(_cursorIndexOfSeverity);
            _item = new Insight(_tmpId,_tmpTimestamp,_tmpType,_tmpScore,_tmpTitle,_tmpDescription,_tmpSeverity);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getRecentSessions(final int limit,
      final Continuation<? super List<AppSession>> $completion) {
    final String _sql = "SELECT * FROM app_sessions ORDER BY startTime DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppSession>>() {
      @Override
      @NonNull
      public List<AppSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfTotalScrolls = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScrolls");
          final int _cursorIndexOfInteractionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "interactionCount");
          final int _cursorIndexOfNotificationCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationCount");
          final int _cursorIndexOfIsLateNight = CursorUtil.getColumnIndexOrThrow(_cursor, "isLateNight");
          final List<AppSession> _result = new ArrayList<AppSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpAppPackage;
            _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final int _tmpTotalScrolls;
            _tmpTotalScrolls = _cursor.getInt(_cursorIndexOfTotalScrolls);
            final int _tmpInteractionCount;
            _tmpInteractionCount = _cursor.getInt(_cursorIndexOfInteractionCount);
            final int _tmpNotificationCount;
            _tmpNotificationCount = _cursor.getInt(_cursorIndexOfNotificationCount);
            final boolean _tmpIsLateNight;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLateNight);
            _tmpIsLateNight = _tmp != 0;
            _item = new AppSession(_tmpId,_tmpAppPackage,_tmpStartTime,_tmpEndTime,_tmpTotalScrolls,_tmpInteractionCount,_tmpNotificationCount,_tmpIsLateNight);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getSessionsSince(final long fromTime,
      final Continuation<? super List<AppSession>> $completion) {
    final String _sql = "SELECT * FROM app_sessions WHERE startTime >= ? ORDER BY startTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppSession>>() {
      @Override
      @NonNull
      public List<AppSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfTotalScrolls = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScrolls");
          final int _cursorIndexOfInteractionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "interactionCount");
          final int _cursorIndexOfNotificationCount = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationCount");
          final int _cursorIndexOfIsLateNight = CursorUtil.getColumnIndexOrThrow(_cursor, "isLateNight");
          final List<AppSession> _result = new ArrayList<AppSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpAppPackage;
            _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final int _tmpTotalScrolls;
            _tmpTotalScrolls = _cursor.getInt(_cursorIndexOfTotalScrolls);
            final int _tmpInteractionCount;
            _tmpInteractionCount = _cursor.getInt(_cursorIndexOfInteractionCount);
            final int _tmpNotificationCount;
            _tmpNotificationCount = _cursor.getInt(_cursorIndexOfNotificationCount);
            final boolean _tmpIsLateNight;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLateNight);
            _tmpIsLateNight = _tmp != 0;
            _item = new AppSession(_tmpId,_tmpAppPackage,_tmpStartTime,_tmpEndTime,_tmpTotalScrolls,_tmpInteractionCount,_tmpNotificationCount,_tmpIsLateNight);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentInsights(final int limit,
      final Continuation<? super List<Insight>> $completion) {
    final String _sql = "SELECT * FROM insights ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Insight>>() {
      @Override
      @NonNull
      public List<Insight> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
          final List<Insight> _result = new ArrayList<Insight>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Insight _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpSeverity;
            _tmpSeverity = _cursor.getString(_cursorIndexOfSeverity);
            _item = new Insight(_tmpId,_tmpTimestamp,_tmpType,_tmpScore,_tmpTitle,_tmpDescription,_tmpSeverity);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentHabitLoops(final int limit,
      final Continuation<? super List<HabitLoop>> $completion) {
    final String _sql = "SELECT * FROM habit_loops ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HabitLoop>>() {
      @Override
      @NonNull
      public List<HabitLoop> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSequencePackages = CursorUtil.getColumnIndexOrThrow(_cursor, "sequencePackages");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfLoopDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "loopDurationMs");
          final int _cursorIndexOfTriggerType = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerType");
          final List<HabitLoop> _result = new ArrayList<HabitLoop>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HabitLoop _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSequencePackages;
            _tmpSequencePackages = _cursor.getString(_cursorIndexOfSequencePackages);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final long _tmpLoopDurationMs;
            _tmpLoopDurationMs = _cursor.getLong(_cursorIndexOfLoopDurationMs);
            final String _tmpTriggerType;
            if (_cursor.isNull(_cursorIndexOfTriggerType)) {
              _tmpTriggerType = null;
            } else {
              _tmpTriggerType = _cursor.getString(_cursorIndexOfTriggerType);
            }
            _item = new HabitLoop(_tmpId,_tmpSequencePackages,_tmpTimestamp,_tmpLoopDurationMs,_tmpTriggerType);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getHabitLoopsSince(final long fromTime,
      final Continuation<? super List<HabitLoop>> $completion) {
    final String _sql = "SELECT * FROM habit_loops WHERE timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HabitLoop>>() {
      @Override
      @NonNull
      public List<HabitLoop> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSequencePackages = CursorUtil.getColumnIndexOrThrow(_cursor, "sequencePackages");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfLoopDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "loopDurationMs");
          final int _cursorIndexOfTriggerType = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerType");
          final List<HabitLoop> _result = new ArrayList<HabitLoop>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HabitLoop _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSequencePackages;
            _tmpSequencePackages = _cursor.getString(_cursorIndexOfSequencePackages);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final long _tmpLoopDurationMs;
            _tmpLoopDurationMs = _cursor.getLong(_cursorIndexOfLoopDurationMs);
            final String _tmpTriggerType;
            if (_cursor.isNull(_cursorIndexOfTriggerType)) {
              _tmpTriggerType = null;
            } else {
              _tmpTriggerType = _cursor.getString(_cursorIndexOfTriggerType);
            }
            _item = new HabitLoop(_tmpId,_tmpSequencePackages,_tmpTimestamp,_tmpLoopDurationMs,_tmpTriggerType);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentInterruptions(final int limit,
      final Continuation<? super List<Interruption>> $completion) {
    final String _sql = "SELECT * FROM interruptions ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Interruption>>() {
      @Override
      @NonNull
      public List<Interruption> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfInterruptingPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "interruptingPackage");
          final int _cursorIndexOfInterruptedAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "interruptedAppPackage");
          final int _cursorIndexOfWasTyping = CursorUtil.getColumnIndexOrThrow(_cursor, "wasTyping");
          final int _cursorIndexOfTimeToReturnMs = CursorUtil.getColumnIndexOrThrow(_cursor, "timeToReturnMs");
          final List<Interruption> _result = new ArrayList<Interruption>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Interruption _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpInterruptingPackage;
            _tmpInterruptingPackage = _cursor.getString(_cursorIndexOfInterruptingPackage);
            final String _tmpInterruptedAppPackage;
            _tmpInterruptedAppPackage = _cursor.getString(_cursorIndexOfInterruptedAppPackage);
            final boolean _tmpWasTyping;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfWasTyping);
            _tmpWasTyping = _tmp != 0;
            final Long _tmpTimeToReturnMs;
            if (_cursor.isNull(_cursorIndexOfTimeToReturnMs)) {
              _tmpTimeToReturnMs = null;
            } else {
              _tmpTimeToReturnMs = _cursor.getLong(_cursorIndexOfTimeToReturnMs);
            }
            _item = new Interruption(_tmpId,_tmpTimestamp,_tmpInterruptingPackage,_tmpInterruptedAppPackage,_tmpWasTyping,_tmpTimeToReturnMs);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getInterruptionsSince(final long fromTime,
      final Continuation<? super List<Interruption>> $completion) {
    final String _sql = "SELECT * FROM interruptions WHERE timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Interruption>>() {
      @Override
      @NonNull
      public List<Interruption> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfInterruptingPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "interruptingPackage");
          final int _cursorIndexOfInterruptedAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "interruptedAppPackage");
          final int _cursorIndexOfWasTyping = CursorUtil.getColumnIndexOrThrow(_cursor, "wasTyping");
          final int _cursorIndexOfTimeToReturnMs = CursorUtil.getColumnIndexOrThrow(_cursor, "timeToReturnMs");
          final List<Interruption> _result = new ArrayList<Interruption>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Interruption _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpInterruptingPackage;
            _tmpInterruptingPackage = _cursor.getString(_cursorIndexOfInterruptingPackage);
            final String _tmpInterruptedAppPackage;
            _tmpInterruptedAppPackage = _cursor.getString(_cursorIndexOfInterruptedAppPackage);
            final boolean _tmpWasTyping;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfWasTyping);
            _tmpWasTyping = _tmp != 0;
            final Long _tmpTimeToReturnMs;
            if (_cursor.isNull(_cursorIndexOfTimeToReturnMs)) {
              _tmpTimeToReturnMs = null;
            } else {
              _tmpTimeToReturnMs = _cursor.getLong(_cursorIndexOfTimeToReturnMs);
            }
            _item = new Interruption(_tmpId,_tmpTimestamp,_tmpInterruptingPackage,_tmpInterruptedAppPackage,_tmpWasTyping,_tmpTimeToReturnMs);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentMoodCheckins(final int limit,
      final Continuation<? super List<UserEvent>> $completion) {
    final String _sql = "SELECT * FROM user_events WHERE eventType = 'MOOD_CHECKIN' ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserEvent>>() {
      @Override
      @NonNull
      public List<UserEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfMetadataJson = CursorUtil.getColumnIndexOrThrow(_cursor, "metadataJson");
          final List<UserEvent> _result = new ArrayList<UserEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final String _tmpAppPackage;
            if (_cursor.isNull(_cursorIndexOfAppPackage)) {
              _tmpAppPackage = null;
            } else {
              _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            }
            final String _tmpMetadataJson;
            if (_cursor.isNull(_cursorIndexOfMetadataJson)) {
              _tmpMetadataJson = null;
            } else {
              _tmpMetadataJson = _cursor.getString(_cursorIndexOfMetadataJson);
            }
            _item = new UserEvent(_tmpId,_tmpTimestamp,_tmpEventType,_tmpAppPackage,_tmpMetadataJson);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getMoodCheckinsSince(final long fromTime,
      final Continuation<? super List<UserEvent>> $completion) {
    final String _sql = "SELECT * FROM user_events WHERE eventType = 'MOOD_CHECKIN' AND timestamp >= ? ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserEvent>>() {
      @Override
      @NonNull
      public List<UserEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfMetadataJson = CursorUtil.getColumnIndexOrThrow(_cursor, "metadataJson");
          final List<UserEvent> _result = new ArrayList<UserEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final String _tmpAppPackage;
            if (_cursor.isNull(_cursorIndexOfAppPackage)) {
              _tmpAppPackage = null;
            } else {
              _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            }
            final String _tmpMetadataJson;
            if (_cursor.isNull(_cursorIndexOfMetadataJson)) {
              _tmpMetadataJson = null;
            } else {
              _tmpMetadataJson = _cursor.getString(_cursorIndexOfMetadataJson);
            }
            _item = new UserEvent(_tmpId,_tmpTimestamp,_tmpEventType,_tmpAppPackage,_tmpMetadataJson);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentEventsByType(final String eventType, final int limit,
      final Continuation<? super List<UserEvent>> $completion) {
    final String _sql = "SELECT * FROM user_events WHERE eventType = ? ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, eventType);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserEvent>>() {
      @Override
      @NonNull
      public List<UserEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfMetadataJson = CursorUtil.getColumnIndexOrThrow(_cursor, "metadataJson");
          final List<UserEvent> _result = new ArrayList<UserEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final String _tmpAppPackage;
            if (_cursor.isNull(_cursorIndexOfAppPackage)) {
              _tmpAppPackage = null;
            } else {
              _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            }
            final String _tmpMetadataJson;
            if (_cursor.isNull(_cursorIndexOfMetadataJson)) {
              _tmpMetadataJson = null;
            } else {
              _tmpMetadataJson = _cursor.getString(_cursorIndexOfMetadataJson);
            }
            _item = new UserEvent(_tmpId,_tmpTimestamp,_tmpEventType,_tmpAppPackage,_tmpMetadataJson);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getEventsByTypeSince(final String eventType, final long fromTime,
      final Continuation<? super List<UserEvent>> $completion) {
    final String _sql = "SELECT * FROM user_events WHERE eventType = ? AND timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, eventType);
    _argIndex = 2;
    _statement.bindLong(_argIndex, fromTime);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UserEvent>>() {
      @Override
      @NonNull
      public List<UserEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfMetadataJson = CursorUtil.getColumnIndexOrThrow(_cursor, "metadataJson");
          final List<UserEvent> _result = new ArrayList<UserEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final String _tmpAppPackage;
            if (_cursor.isNull(_cursorIndexOfAppPackage)) {
              _tmpAppPackage = null;
            } else {
              _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            }
            final String _tmpMetadataJson;
            if (_cursor.isNull(_cursorIndexOfMetadataJson)) {
              _tmpMetadataJson = null;
            } else {
              _tmpMetadataJson = _cursor.getString(_cursorIndexOfMetadataJson);
            }
            _item = new UserEvent(_tmpId,_tmpTimestamp,_tmpEventType,_tmpAppPackage,_tmpMetadataJson);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
