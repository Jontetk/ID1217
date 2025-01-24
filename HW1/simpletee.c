#ifndef _REENTRANT 
#define _REENTRANT 
#endif 


#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_Size 20
struct queue
{
    char* buffer;
    size_t len;
    struct queue* next;
    int readtimes;
};
struct queue *messQueue;

/**
    stdin reader write to queue

    both writers read from the queue elems, move forward
    if both has read the old queue head gone
    if no next left wait and reader send broadcast to signal continue
 */

pthread_mutex_t lock;

pthread_mutex_t queueLock;

pthread_cond_t cond;

pthread_mutex_t nextLock;

int reqReadTimes = 2;


void* printWriter(void* arg){
    
    struct queue *curr = messQueue;
    struct queue *next;
    while(1) {
        char* currbuff;
        size_t currlen;
        int nextNotNull = 0;
        pthread_mutex_lock(&nextLock);
        if (curr->next != NULL) {
            next = curr->next;
            curr->readtimes++;
            
            // free after read 2 times by both
            if(curr->readtimes == reqReadTimes) {
                free(curr->buffer);
                curr->next = NULL;
                free(curr);

            }
                
            currbuff = next->buffer;
            currlen = next->len;
            next->readtimes++;
            curr = next;
            nextNotNull = 1;
            
        }
        pthread_mutex_unlock(&nextLock);
        if (nextNotNull == 1)
            printf("%.*s",currlen,currbuff);

        // cond lock to make it wait if next elem is null
        else{
        pthread_mutex_lock(&queueLock);
        pthread_cond_wait(&cond,&queueLock);
        pthread_mutex_unlock(&queueLock);
        }
    }
}

void *fileWriter (void* arg){
    FILE* fptr;
    fptr = fopen((char *)arg, "w");
    struct queue *curr = messQueue;
    struct queue *next;
    while(1) {
        char* currbuff;
        size_t currlen;
        int nextNotNull = 0;
        pthread_mutex_lock(&nextLock);
        if (curr->next != NULL) {
            next = curr->next;
            curr->readtimes++;
            
            // free after read 2 times by both
            if(curr->readtimes == reqReadTimes) {
                free(curr->buffer);
                curr->next = NULL;
                free(curr);

            }
                
            currbuff = next->buffer;
            currlen = next->len;
            next->readtimes++;
            curr = next;
            nextNotNull = 1;
            
        }
        pthread_mutex_unlock(&nextLock);
        if (nextNotNull == 1){
            //fprintf(fptr, "%.*s",currlen,currbuff);
            fprintf(fptr,"%.*s",currlen,currbuff);
            fflush(fptr);
        }else{
            // cond lock to make it wait if next elem is null
            pthread_mutex_lock(&queueLock);
            pthread_cond_wait(&cond,&queueLock);
            pthread_mutex_unlock(&queueLock);
        }
    }
    
}


int main(int argc, char *argv[]) {
    pthread_mutex_init(&lock, NULL);
    pthread_mutex_init(&queueLock, NULL);
    pthread_cond_init(&cond, NULL);
    pthread_mutex_init(&nextLock, NULL);
    pthread_t printThread;
    pthread_t fileThread;
    messQueue = (struct queue*)malloc(sizeof(struct queue));

    messQueue->next = NULL;
    messQueue->buffer = NULL;
    messQueue->readtimes = 2;
    if ((argc) >= 2) {
        char* filename = argv[1];
        pthread_create(&fileThread,NULL,&fileWriter,(void *)filename); 
        reqReadTimes = 4;
    }
    pthread_create(&printThread,NULL,&printWriter,NULL);
    struct queue *curr = messQueue;

    while(1) {
        struct queue* next = (struct queue*)malloc(sizeof(struct queue));
        
        
        
        next->buffer = NULL;
        next->len = 0;
        
        char* tempbuff;
        size_t templen = 0;

        if(getline(&tempbuff, &templen, stdin) == -1)// len &  buffer incremented when 
            printf("EOL or ERROR\n");

        next->buffer = malloc(templen);
        next->len = templen;
        strcpy(next->buffer,tempbuff);
        pthread_mutex_lock(&nextLock);
        curr->next = next;
        pthread_mutex_unlock(&nextLock);
        curr = next;

        pthread_cond_broadcast(&cond); // buffer is written so broadcast
    }

}





   









