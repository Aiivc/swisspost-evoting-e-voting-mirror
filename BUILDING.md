# Building guide

To easily build the e-voting system, we provide a Dockerfile describing the minimal environment required, in
the [e-voting-infrastructure](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure) repository. Building the image from it and working inside a
container is the recommended way to build the e-voting system, since it requires no installation nor configuration on the user machine, except
having to install Docker.

## Prerequisites

- **Windows OS**

  The build process has been specifically tested and approved on the Windows operating system (Windows 11) running the Docker
  image described below. We therefore support only Windows.

- **x86 Architecture**

  The build process is specifically tailored for an x86 architecture. This is due to unique aspects of the Frontend modules loaded from Node, which
  may not function correctly under other architectures such as ARM.

- **Have a Unix shell**

  To easily configure the e-voting environment, various Linux commands are useful. Therefore, you need to have a Unix shell available on the
  Windows machine. You can, for example, use the [portable Git-bash](https://git-scm.com/download/win).

- **Install Docker Desktop on Windows**

  Please refer to the official [Get Docker](https://docs.docker.com/desktop/install/windows-install/) guide. Make sure to download the latest
  available version.

- **GitLab connectivity**

  The Dockerfile used to create the build environment and the e-voting system itself are published on GitLab.

- **Memory**

  The result of the build process is a tarball containing the full e-voting system which requires a significant amount of memory. Please ensure the
  drive that hosts your working directory (for example `C:/swisspost-evoting`) has at least 15GB of free space.

- **Optional: Availability of a published compatible end-to-end**

  In case you want to perform an end-to-end test with the resulting built e-voting system, please check if the corresponding version
  of [end-to-end](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure/-/blob/master/README.md#e-voting-supported-versions) exists.

## Prepare your working directories

The build produces several artifacts. Use one directory per e-voting version under a dedicated base directory (for example `C:/swisspost-evoting`),
and inside keep the sources of the build image separate from its output with two subdirectories:

```
C:/swisspost-evoting/
└── <E-VOTING_VERSION>/   (one directory per e-voting version)
    ├── builder/          (will hold the e-voting-infrastructure clone used to build the Docker image)
    └── work/             (shared volume of the build container)
```

The `builder` directory holds the [e-voting-infrastructure](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure) clone you build the Docker image
from. The `work` directory is the shared volume of the build
container. Because each version lives in its own directory, builds never interfere with one another, and you can keep several versions side by side.
To discard a version, simply delete its directory.

For example, for e-voting 1.6.2.3-SNAPSHOT the structure is:

```
C:/swisspost-evoting/
└── 1.6.2.3-SNAPSHOT/
    ├── builder/
    └── work/
```

which you can create with:

```sh
mkdir -p /c/swisspost-evoting/1.6.2.3-SNAPSHOT/builder
mkdir -p /c/swisspost-evoting/1.6.2.3-SNAPSHOT/work
```

## Build the Docker image

To build the image, you need to clone the [e-voting-infrastructure](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure) repository and checkout the
tag matching the e-voting version you want to build:

```sh
cd /c/swisspost-evoting/<E-VOTING_VERSION>/builder
git clone -b e-voting-infrastructure-<E-VOTING_VERSION> https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure.git
cd e-voting-infrastructure/build-image
docker build -f evoting-build.Dockerfile -t evoting-build:<E-VOTING_VERSION> .
```

The repository was renamed to `e-voting-infrastructure`. Releases up to and including 1.6.2.3-SNAPSHOT keep their original `infrastructure-<E-VOTING_VERSION>` tags, which were not recreated under the new name, so the 1.6.2.3-SNAPSHOT example below still checks out `infrastructure-1.6.2.3-SNAPSHOT`. Releases made after the rename are tagged `e-voting-infrastructure-<E-VOTING_VERSION>`.

For example, to build e-voting 1.6.2.3-SNAPSHOT:

```sh
cd /c/swisspost-evoting/1.6.2.3-SNAPSHOT/builder
git clone -b infrastructure-1.6.2.3-SNAPSHOT https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure.git
cd e-voting-infrastructure/build-image
docker build -f evoting-build.Dockerfile -t evoting-build:1.6.2.3-SNAPSHOT .
```

See the [build image documentation](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure/-/blob/master/build-image/README.md) for
more details.

## Run the Docker image in a container

Run the command

```sh
docker run -v <WORKING_DIRECTORY>:/home/baseuser/data -it evoting-build:<E-VOTING_VERSION>
```

When running the Docker image, you need to specify a shared volume between your machine and the Docker container. This shared volume is the `work`
directory you prepared above. **It must be empty.**

For example, to run the e-voting 1.6.2.3-SNAPSHOT build image:

```sh
winpty docker run -v c:\\swisspost-evoting\\1.6.2.3-SNAPSHOT\\work:/home/baseuser/data -it evoting-build:1.6.2.3-SNAPSHOT
```

If you select the “Use MinTTY” option when you have installed your bash, your Bash prompt will be hosted in the MinTTY terminal emulator, rather than
the CMD console that ships with Windows. The MinTTY terminal emulator is not compatible with Windows console programs unless you prefix your commands
with winpty.

As we build on linux and our artifacts are created with Windows we need 'Wine'.
It is automatically downloaded in the 'evoting-build' docker image.

## Run the e-voting build in the Docker container

After having successfully run the Docker image, you are connected to the bash of the Docker container. Now, in the container's bash, you need to run
the build script:

```sh
./build.sh -ev <E-VOTING_VERSION> -vv <VERIFIER_VERSION> -dv <DATA-INTEGRATION-SERVICE_VERSION>
```

For example, if you want to build the e-voting system 1.6.2.3-SNAPSHOT, the verifier 1.7.2.3 and the data-integration-service 2.10.2.1 you need to run:

```sh
./build.sh -ev 1.6.2.3-SNAPSHOT -vv 1.7.2.3 -dv 2.10.2.1
```

The version passed to `-ev` must match the infrastructure tag you used to build the image, that is `e-voting-infrastructure-<version>`, or
`infrastructure-<version>` for releases up to 1.6.2.3-SNAPSHOT as noted above, because the image pins the JDK, Maven and
Node.js versions for that specific e-voting version. The build script ensures that the correct build dependencies are provided using
the [environment-check script](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure/-/blob/master/build-image/resources/environment-checker.sh).
Building with a mismatched image fails the environment check.

If you do not provide the versions of the e-voting system, the verifier and/or the data-integration-service, the build script will use the latest
master version of each missing repository version.

The build process will take some time, depending on the versions you want to build and the performance of your machine, but you can expect around 25
minutes.

Once the process of building is achieved, you can exit the container with the `exit` command.

In the `work` directory (`C:/swisspost-evoting/<E-VOTING_VERSION>/work`), there will be

- a `build.tar.gz` archive containing the built e-voting system
- a `prepare-e2e.sh` script that you can use to configure and deploy locally all services needed to run an e-voting end-to-end test.

## Remarks

- For detailed instructions on how to use the prepare-e2e.sh script, please refer to
  the [README.md](https://gitlab.com/swisspost-evoting/e-voting/e-voting-infrastructure/-/blob/master/README.md) of the e-voting infrastructure repository.
- Our build is fully [reproducible](https://reproducible-builds.org/), allowing researchers to verify the path from source code to binaries.
