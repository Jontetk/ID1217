/* matrix summation using OpenMP

   usage with gcc (version 4.2 or higher required):
     gcc -O -fopenmp -o matrixSum-openmp matrixSum-openmp.c 
     ./matrixSum-openmp size numWorkers

*/

#include <omp.h>
#include <limits.h>
#include <math.h>
#include <stdio.h>
#define MAXSIZE 10000  /* maximum matrix size */
#define MAXWORKERS 8   /* maximum number of workers */

int numWorkers;
int size; 
int matrix[MAXSIZE][MAXSIZE];
void *Worker(void *);

double matrixCalc(int numWorkers, int size) {
  double start_time, end_time;

  
  int i, j, total=0;
  omp_set_num_threads(numWorkers);

  
  for (i = 0; i < size; i++) {
    //  printf("[ ");
	  for (j = 0; j < size; j++) {
      matrix[i][j] = rand()%99;
      //	  printf(" %d", matrix[i][j]);
	  }
	  //	  printf(" ]\n");
  }
 struct minMaxStruct {
  int value;
  int x;
  int y;
}; 

struct minMaxStruct min, max;
min.value = INT_MAX;
max.value = INT_MIN;


  #pragma omp declare reduction(get_max: struct minMaxStruct :\
  omp_out = omp_out.value > omp_in.value ? omp_out: omp_in)\
  initializer(omp_priv=(omp_orig))
  
  #pragma omp declare reduction(get_min: struct minMaxStruct :\
  omp_out = omp_out.value < omp_in.value ? omp_out: omp_in)\
  initializer(omp_priv=(omp_orig))
  

  start_time = omp_get_wtime();
#pragma omp parallel for reduction (+:total) reduction (get_max:max) reduction(get_min:min)  private(j)
  for (i = 0; i < size; i++)
    for (j = 0; j < size; j++){
      total += matrix[i][j];
      
      if(matrix[i][j] > max.value){
        max.value = matrix[i][j];
        max.x = i;
        max.y = j;
        
      }
      if (matrix[i][j] < min.value) {
        min.value = matrix[i][j];
        min.x = i;
        min.y = j;
      }
    }
// implicit barrier

  end_time = omp_get_wtime();
  //printf("MIN: %d at (%d,%d), MAX: %d at (%d,%d)\n",min.value,min.x,min.y,max.value,max.x,max.y);
  //printf("the total is %d\n", total);
  //printf("it took %g seconds\n", end_time - start_time);
  
  return end_time-start_time;

}


int compareNums(const void *a,const void *b){
      return (*(int*)a - *(int*)b);
}


// Calculate median of time from matrixCalc that has been run RUNTIMES 
#define RUNTIMES 5 
double matrixMedianCalc(int workers, int size) 
{
    
    double time[RUNTIMES];
    for(int k=0; k<RUNTIMES; k++){
      time[k] = matrixCalc(workers,size);
    }

    qsort(time, RUNTIMES, sizeof(double), compareNums);
    double medianTime;
      if (RUNTIMES % 2 == 0) {
          medianTime = (time[(RUNTIMES / 2) - 1] + time[RUNTIMES / 2]) / 2.0;
      }
      else {
          medianTime = time[(RUNTIMES / 2)+1];
      }



  return medianTime;

}

int main() {
  int size;
  for(int j = 1; j<5;j++) {
    size = (int)pow(10,j);
    double singletime = matrixMedianCalc(1, size);
    for (int workers = 1; workers<=129; workers*=2) {
      double multitme = matrixMedianCalc(workers, size);
     //printf("speedup: %g,seconds: %g, processors: %d,size: %d\n",singletime/multitme,multitme,workers, size);

     printf("%d, %d, %g, %g\n",size,workers,multitme,singletime/multitme);
    }
  }


  return 0;
  
}





