#include <omp.h>
#include <limits.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>


#define TASK_SIZE 100

int partition(int arr[], int low, int high)
{
    int pivot = arr[high];
    int i = low; //temp pivot index

    for (int j = low; j < high; j++){
        if(arr[j] <= pivot){
            // swap current with temp index
            int temp = arr[j];
            arr[j] = arr[i];
            arr[i] = temp; 
            i++;
        }

    }
    // swap pivot with loast index
    int temp = arr[high];
    arr[high] = arr[i];
    arr[i] = temp; 
  

    
    /* code */
    return i;
}

void quicksort(int arr[], int low, int high)
{
    if(low < high) {
       
  

    int pivotLoc = partition(arr, low, high); 

    #pragma omp task shared(arr) if (high-low > TASK_SIZE)
    {
        quicksort(arr,low, pivotLoc-1);// lower part
    }
    #pragma omp task shared(arr) if(high-low > TASK_SIZE)
    {
        quicksort(arr, pivotLoc+1, high);
    }
    
    }
}

/// @brief Gets time 
/// @param origArr array with random values to copy from for use
/// @param arraySize size of arraySize
/// @param workers amount of workers used in work
/// @return 
double work(int origArr[], int arraySize,int workers) {
    omp_set_num_threads(workers);
    int arr[arraySize];
    for(int i = 0; i < arraySize; i++) { // use reverse sorted array
        arr[i] = origArr[i];
    }

    double start_time, end_time;
    start_time = omp_get_wtime();
    #pragma omp parallel 
    {
        #pragma omp single 
        {
        quicksort(arr, 0, arraySize-1);
        }   

    }
    end_time = omp_get_wtime();
        return end_time-start_time;
}


int compareNums(const void *a,const void *b){
    return (*(int*)a - *(int*)b);
}

#define RUNTIMES 10 
double medianWorkCalc(int workers,int arr[], int size) 
{


    double time[RUNTIMES];
    for(int k=0; k<RUNTIMES; k++){
      time[k] = work(arr,size, workers);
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
int main(int argc, char const *argv[])
{
    omp_set_dynamic(0);
    

   // printf("[");
   // for(int i = 0; i< arraySize; i++){
   //     printf("%d, ", arr[i] );
   // }
   // printf("]");

    int max_size = 100000;
    int maxworkers = 128;

    
    for (int size = 1000; size<=max_size; size*=10){
        
        int arr[size];
        for(int i = 0; i < size; i++) { 
            arr[i] = rand();
        }
    
        double singletime = medianWorkCalc(1, arr, size);
    for (int workers = 1; workers<=maxworkers; workers*=2){
 
  
       
        double multitime = medianWorkCalc(workers,arr,size);

        // printf("Size: %d, Workers: %d, Time: %g, Speedup: %g \n",size, workers, medianWorkCalc(workers, arr, size), singletime/multitime);
        printf("%d, %d, %g,  %g \n",size, workers, medianWorkCalc(workers, arr, size), singletime/multitime);

    }

    }
    return 0;
}
