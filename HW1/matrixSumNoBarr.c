/* matrix summation using pthreads

   features: uses a barrier; the Worker[0] computes
             the total sum from partial sums computed by Workers
             and prints the total sum to the standard output

   usage under Linux:
     gcc matrixSum.c -lpthread
     a.out size numWorkers

*/
#ifndef _REENTRANT 
#define _REENTRANT 
#endif 
#include <pthread.h>
#include <stdlib.h>
#include <stdio.h>
#include <stdbool.h>
#include <time.h>
#include <sys/time.h>
#include <limits.h>
#define MAXSIZE 10000  /* maximum matrix size */
#define MAXWORKERS 10   /* maximum number of workers */

pthread_mutex_t totalLock, maxLock,minLock;  /* mutex lock for the barrier */
int numWorkers;           /* number of workers */ 
int numArrived = 0;       /* number who have arrived */


/* timer */
double read_timer() {
    static bool initialized = false;
    static struct timeval start;
    struct timeval end;
    if( !initialized )
    {
        gettimeofday( &start, NULL );
        initialized = true;
    }
    gettimeofday( &end, NULL );
    return (end.tv_sec - start.tv_sec) + 1.0e-6 * (end.tv_usec - start.tv_usec);
}

double start_time, end_time; /* start and end times */
int size, stripSize;  /* assume size is multiple of numWorkers */

struct minMaxStruct{
  int value;
  int index1;
  int index2;
};

//int total = 0;

struct minMaxStruct min, max;

int matrix[MAXSIZE][MAXSIZE]; /* matrix */


void *Worker(void *);

/* read command line, initialize, and create threads */
int main(int argc, char *argv[]) {
  int i, j;
  long l; /* use long in case of a 64-bit system */
  pthread_attr_t attr;
  pthread_t workerid[MAXWORKERS];

  /* Init min max values*/
  min.value = INT_MAX;
  max.value = INT_MIN;

  /* set global thread attributes */
  pthread_attr_init(&attr);
  pthread_attr_setscope(&attr, PTHREAD_SCOPE_SYSTEM);

  /* initialize mutex and condition variable */
  pthread_mutex_init(&totalLock, NULL);
  pthread_mutex_init(&minLock, NULL);
  pthread_mutex_init(&maxLock, NULL);

  /* read command line args if any */
  size = (argc > 1)? atoi(argv[1]) : MAXSIZE;
  numWorkers = (argc > 2)? atoi(argv[2]) : MAXWORKERS;
  if (size > MAXSIZE) size = MAXSIZE;
  if (numWorkers > MAXWORKERS) numWorkers = MAXWORKERS;
  stripSize = size/numWorkers;

  /* initialize the matrix */
  for (i = 0; i < size; i++) {
	  for (j = 0; j < size; j++) {
          matrix[i][j] = rand()%99; //1;
	  }
  }

  /* print the matrix */
#ifdef DEBUG
  for (i = 0; i < size; i++) {
	  printf("[ ");
	  for (j = 0; j < size; j++) {
	    printf(" %d", matrix[i][j]);
	  }
	  printf(" ]\n");
  }
#endif
  void *retTotal;
  int total = 0;
  /* do the parallel work: create the workers */
  start_time = read_timer();
  for (l = 0; l < numWorkers; l++)
    pthread_create(&workerid[l], &attr, Worker, (void *) l);
  for (l = 0; l < numWorkers; l++) {
    retTotal = 0;
    pthread_join(workerid[l],&retTotal);
    total += (int)(retTotal);
  }

  end_time = read_timer();
    /* print results */
  printf("The total is %d\n", total);
  printf("The Max is %d, at (%d,%d)\n", max.value, max.index1, max.index2);
  printf("The Min is %d, at (%d,%d)\n", min.value, min.index1, min.index2);
  printf("The execution time is %g sec\n", end_time - start_time);
}

/* Each worker sums the values in one strip of the matrix.
   After a barrier, worker(0) computes and prints the total */
void *Worker(void *arg) {
  long myid = (long) arg;
  int i, j, first, last;
  int total = 0;
  
  int currentVal;

#ifdef DEBUG
  printf("worker %d (pthread id %d) has started\n", myid, pthread_self());
#endif

  /* determine first and last rows of my strip */
  first = myid*stripSize;
  last = (myid == numWorkers - 1) ? (size - 1) : (first + stripSize - 1); // determines strip depending on myid. last proc takes remaining strips 

 
  /* sum values in my strip */
  

  for (i = first; i <= last; i++){
    for (j = 0; j < size; j++){
      currentVal = matrix[i][j];
      
      //three lines below are  essentially sequential so we get no speedup from concurrency... 
      //pthread_mutex_lock(&totalLock);
      total += currentVal;
      //pthread_mutex_unlock(&totalLock);
      // so instead calc local sum and return that

      if (min.value > currentVal){
        pthread_mutex_lock(&minLock);
         if(min.value > currentVal ){
          min.value = currentVal;
          min.index1 = i;
          min.index2 = j;
        }
        pthread_mutex_unlock(&minLock);
      }

      if(max.value < currentVal){
        pthread_mutex_lock(&maxLock);
        if(max.value < currentVal){ 
          max.value = currentVal;
          max.index1 = i;
          max.index2 = j;
        }
        pthread_mutex_unlock(&maxLock);
      }
  
    }
  }

  pthread_exit((void *) total);
}
