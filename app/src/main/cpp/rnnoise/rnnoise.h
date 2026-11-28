#ifndef RNNOISE_H
#define RNNOISE_H

#include <stdio.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct DenoiseState DenoiseState;
typedef struct RNNModel RNNModel;

#define RNNOISE_FRAME_SIZE 480

int rnnoise_get_size();
int rnnoise_init(DenoiseState *st, RNNModel *model);
DenoiseState *rnnoise_create(RNNModel *model);
void rnnoise_destroy(DenoiseState *st);
float rnnoise_process_frame(DenoiseState *st, float *out, const float *in);

#ifdef __cplusplus
}
#endif

#endif
