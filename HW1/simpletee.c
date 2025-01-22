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
    unsigned int len;
    struct queue* next;
    int readtimes;
};
struct queue messQueue;
/**
    stdin reader write to queue

    both writers read from the queue elems, move forward
    if both has read the old queue head gone
    if no next left wait and reader send broadcast to signal continue
 */


pthread_mutex_t queueLock;
void* printWriter(void* arg){
    printf("here3");
    
    printf("%.*s",messQueue.len,messQueue.buffer);
    
    // think about the part below again sometime
    pthread_mutex_lock(&messQueue);
    messQueue.readtimes++;
    pthread_mutex_unlock(&messQueue);




}




int main(int argc, char *argv[]) {
    pthread_t printThread;

    

    char* line = NULL;
    size_t size = 0;
     
    if(getline(&line, &size, stdin) == -1)// len &  buffer incremented when 
        printf("EOL or ERROR\n");
    printf("here1");
 
    messQueue.len = (unsigned int) size;
    messQueue.buffer = line;


    printf("here2");
      
    pthread_create(&printThread,NULL,&printWriter,NULL);

    while(1) {


    }

}

void *fileWriter (){

   

}








