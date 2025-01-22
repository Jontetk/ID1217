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
#include <stdatomic.h>
#define MAXSIZE 10000  /* maximum matrix size */
#define MAXWORKERS 10   /* maximum number of workers */

pthread_mutex_t m_lock;  /* mutex lock for the barrier */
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
int size;  /* assume size is multiple of numWorkers */

struct minMaxStruct{
  int value;
  int index1;
  int index2;
};

int total;

struct minMaxStruct min, max;



int matrix[MAXSIZE][MAXSIZE]; /* matrix */
atomic_int nextRow = 0;

void *Worker(void *);

/* read command line, initialize, and create threads */
int main(int argc, char *argv[]) {
  int i, j;
  long l; /* use long in case of a 64-bit system */
  pthread_attr_t attr;
  pthread_t workerid[MAXWORKERS];

  /* set global thread attributes */
  pthread_attr_init(&attr);
  pthread_attr_setscope(&attr, PTHREAD_SCOPE_SYSTEM);

  /* initialize mutex and condition variable */
  pthread_mutex_init(&m_lock, NULL);
  total = 0;
  min.value = INT_MAX;
  max.value = INT_MIN;

  /* read command line args if any */
  size = (argc > 1)? atoi(argv[1]) : MAXSIZE;
  numWorkers = (argc > 2)? atoi(argv[2]) : MAXWORKERS;
  if (size > MAXSIZE) size = MAXSIZE;
  if (numWorkers > MAXWORKERS) numWorkers = MAXWORKERS;


  /* initialize the matrix */
  for (i = 0; i < size; i++) {
	  for (j = 0; j < size; j++) {
          matrix[i][j] = rand()%99;//1; 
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

  /* do the parallel work: create the workers */
  start_time = read_timer();
  for (l = 0; l < numWorkers; l++)
    pthread_create(&workerid[l], &attr, Worker, (void *) l);
  for (l = 0; l < numWorkers; l++)
    pthread_join(workerid[l],NULL);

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
  int  j, row, loc_total,currentVal;
  loc_total = 0;
  struct minMaxStruct loc_min,loc_max;
  loc_min.value = INT_MAX;
  loc_max.value = INT_MIN;
  #ifdef DEBUG
    printf("worker %d (pthread id %d) has started\n", myid, pthread_self());
  #endif

  while(true){
    row = atomic_fetch_add(&nextRow, 1);
    if (row >= size) // bag empty i.e. no rows left to process
      break;
    

    /*Find min max sum of the row */
    for (j = 0; j < size; j++){

      currentVal = matrix[row][j];


      loc_total += currentVal;
      if (loc_min.value > currentVal){
          loc_min.value = currentVal;
          loc_min.index1 = row;
          loc_min.index2 = j;
        }
      if(loc_max.value < currentVal){
          loc_max.value = currentVal;
          loc_max.index1 = row;
          loc_max.index2 = j;
        }
    }


  
  }
    pthread_mutex_lock(&m_lock);
    total += loc_total;
    if (loc_min.value < min.value) {
      min = loc_min;
    }
    if (loc_max.value > max.value) {
      max = loc_max;
    }
    pthread_mutex_unlock(&m_lock);
  
}    

 

