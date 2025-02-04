#include <omp.h>
#include <limits.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>




int quicksort(int arr[], int low, int high)
{
    if(low >= high || low < 0){
        return 0;
    }
    int pivotLoc = partition(arr, low, high);
    #pragma omp task shared(arr)
    quicksort(arr,low, pivotLoc-1); // lower part
    #pragma omp task shared(arr)
    quicksort(arr, pivotLoc+1, high);
}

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


int main(int argc, char const *argv[])
{
    int workers = 100;
    omp_set_num_threads(workers);
    int arraySize = 100;
    int *arr =malloc(100*sizeof(int));
    for(int i = 0; i < arraySize; i++) {
        arr[i] = rand() % 100;
    }
    
    double start_time, end_time;
    start_time = omp_get_wtime();
    quicksort(&arr, 0, sizeof(arr)/sizeof(arr[0])-1);
    end_time = omp_get_wtime();

    printf("[");
    for(int i = 0; i< sizeof(arr)/sizeof(arr[0]); i++){
        printf("%d, ", arr[i] );
    }
    printf("]");
    printf("Time:%g\n",end_time-start_time);


    /* code */
    return 0;
}
