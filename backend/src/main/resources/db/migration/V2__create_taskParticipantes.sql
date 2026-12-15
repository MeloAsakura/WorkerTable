CREATE TABLE TASK_PARTICIPANTES(
                                   TASK_ID BIGINT NOT NULL,
                                   PARTICIPANTE_ID BIGINT NOT NULL,

                                   PRIMARY KEY (TASK_ID,PARTICIPANTE_ID),

                                   FOREIGN KEY(TASK_ID) REFERENCES TASK(TASK_ID) ON DELETE CASCADE ,
                                   FOREIGN KEY (PARTICIPANTE_ID) REFERENCES USER(USER_ID) ON DELETE CASCADE
);

