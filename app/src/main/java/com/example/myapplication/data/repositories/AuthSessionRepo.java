package com.example.myapplication.data.repositories;

import android.content.Context;

import com.example.myapplication.data.dao.AuthSessionDAO;
import com.example.myapplication.data.database.LocalAppDatabase;
import com.example.myapplication.data.database.LocalDatabaseProvider;
import com.example.myapplication.data.entity.AuthSession;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

public class AuthSessionRepo {
    private final AuthSessionDAO authSessionDAO;
    private final ExecutorService executor;

    public AuthSessionRepo(Context context){
        LocalAppDatabase db= LocalDatabaseProvider.getInstance(context);
        this.authSessionDAO=db.authSessionDAO();
        this.executor=LocalDatabaseProvider.executor();

    }

    public void createSession(AuthSession authSession, Consumer<Long> onInserted){

        executor.execute(()->{
            Long sessionId=authSessionDAO.insert(authSession);
            LocalDatabaseProvider.runOnMain(()->{onInserted.accept(sessionId);});

        });



    }

    public void getAllSessions(AuthSession authSession, Consumer<ArrayList<AuthSession>> onFetched){
        executor.execute(()->{
            ArrayList<AuthSession> sessions=new ArrayList<>(authSessionDAO.getAllSessions());
            LocalDatabaseProvider.runOnMain(()->{onFetched.accept(sessions);});
        });

    }
    public void getCurrentSession(Consumer<AuthSession> onFetched){
        executor.execute(()->{
            AuthSession session=authSessionDAO.getSessionFirst();
            LocalDatabaseProvider.runOnMain(()->{onFetched.accept(session);});
        });

    }

    public void getSessionById(Long sessionId,Consumer<AuthSession> onFetched){
        executor.execute(()->{
            AuthSession session=authSessionDAO.getSessionById(sessionId);
            LocalDatabaseProvider.runOnMain(()->{onFetched.accept(session);});
        });
    }

    public void deleteSessionById(Long sessionId,Consumer<Integer> onDeleted){
        executor.execute(()->{
            Integer rowsAffected=authSessionDAO.deleteSessionById(sessionId);
            LocalDatabaseProvider.runOnMain(()->{onDeleted.accept(rowsAffected);});
        });
    }
}
